package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.ApiReqLogContent;
import cn.caijiajia.htestauto.dto.CaseDataWithActualVO;
import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.api.NestedParameter;
import cn.caijiajia.htestauto.dto.api.OpType;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.dto.ApiRequestInfo;
import cn.caijiajia.htestengine.dto.BuildRequestParamDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteLastMetaDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.AiGenerateFuzzingReqMapper;
import cn.caijiajia.htestengine.service.AiGenerateFuzzingReqService;
import cn.caijiajia.htestengine.service.CaseInfoService;
import cn.caijiajia.htestengine.service.EntryInfoService;
import cn.caijiajia.htestengine.service.TaskCaseRunLogService;
import cn.caijiajia.htestengine.utils.AiAssistantUtils;
import cn.caijiajia.htestengine.utils.EngineStringUtils;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Request;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONString;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenxiao
 * @date 2024/3/20
 * 请求组装，apicenter获取接口详情，使用计算出的实际参数值，组装为可直接调用的http接口
 */
@Component
@Slf4j
public class BuildRequestHandle extends AbstractHandle<BuildRequestParamDTO, ApiRequestInfo> implements InitializingBean {

    private static final String HOST = "host";

    public static final String NULL_SYMBOL = "[NULL]";
    public static final String EMPTY_SYMBOL = "[EMPTY]";
    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private EntryInfoService entryInfoService;


    @Resource
    private AiGenerateFuzzingReqMapper aiGenerateFuzzingReqMapper;

    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;

    @Resource
    private AiGenerateFuzzingReqService aiGenerateFuzzingReqService;

    @Resource
    private Configs configs;

    @Resource
    private AiAssistantUtils aiAssistantUtils;


    @Override
    protected ApiRequestInfo doHandle(Long flowCaseId, Long caseId, BuildRequestParamDTO paramDTO) throws Exception {
        CaseInfoDO caseInfoDO = caseInfoService.getById(caseId);
        List<CaseDataWithActualVO> actualVOList = paramDTO.getParamValues();
        log.info("请求参数过滤前实际值，actualVOList={}", JSON.toJSONString(actualVOList));
        //过滤OP:DEL的数据
        actualVOList.stream().forEach(actualVO -> {
            filterDelParam(actualVO);
        });

        log.info("请求参数过滤后实际值，actualVOList={}", JSON.toJSONString(actualVOList));

        //获取请求入口中，非参数化的参数
        List<EntryParamVO> entryParamVOList = entryInfoService.getEntryConstantReqParam(caseInfoDO.getEntryId(), paramDTO.getEnv());
        //1.请求入口中获取host
        List<EntryParamVO> hostParam = entryParamVOList.stream().filter(entryParamVO -> HOST.equals(entryParamVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(hostParam)) {
            throw new HTestEngineException("请求入口中缺少host配置");
        }
        String host = hostParam.get(0).getValue();
        if (StringUtils.isEmpty(host) || !host.startsWith("http")) {
            throw new HTestEngineException("请求入口中host配置错误，请加上协议类型http");
        }

        //1.解析header
        Map<String, String> finalHeadMap = new HashMap<>();
      /*  //1.1.header中，如果是AI生成的，则需要给请求头中添加caseId=uuid
        if (Objects.equals(paramDTO.getGenerateId(), paramDTO.getCaseId())) {
            // uuid
            finalHeadMap.put("X-CaseId", UUID.randomUUID().toString());
        }*/
        List<CaseDataWithActualVO> headActualVOList = actualVOList.stream().filter(item -> "header".equals(item.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(headActualVOList)) {
            //存在header
            CaseDataWithActualVO headActualVO = headActualVOList.get(0);
            List<CaseDataWithActualVO> headParams = headActualVO.getChildren();
            for (CaseDataWithActualVO headParam : headParams) {
                if (!HOST.equals(headParam.getName()) && headParam.getActualValue() != null) {
                    finalHeadMap.put(headParam.getName(), String.valueOf(headParam.getActualValue()));
                }
            }
        }

        //解析cookie
        List<String> cookieList = new ArrayList<>();
        List<CaseDataWithActualVO> cookieActualVOList = actualVOList.stream().filter(item -> "cookie".equals(item.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cookieActualVOList)) {
            //存在cookie
            CaseDataWithActualVO cookieActualVO = headActualVOList.get(0);
            List<CaseDataWithActualVO> cookieParams = cookieActualVO.getChildren();
            for (CaseDataWithActualVO cookieParam : cookieParams) {
                if (cookieParam.getActualValue() != null) {
                    cookieList.add(cookieParam.getName() + "=" + cookieParam.getActualValue());
                }
            }
        }
        if (CollectionUtils.isNotEmpty(cookieList)) {
            String cookie = String.join(";", cookieList);
            finalHeadMap.put("Cookie", cookie);
        }

        //query
        Map<String, String> finalQueryMap = new HashMap<>(10);
        List<CaseDataWithActualVO> queryActualVOList = actualVOList.stream().filter(item -> "query".equals(item.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(queryActualVOList)) {
            CaseDataWithActualVO queryActualVO = queryActualVOList.get(0);
            List<CaseDataWithActualVO> queryParams = queryActualVO.getChildren();
            for (CaseDataWithActualVO queryParam : queryParams) {
                Object value = queryParam.getActualValue();
                if (value != null) {
                    if(NULL_SYMBOL.equals(value)||EMPTY_SYMBOL.equals(value)){
                        finalQueryMap.put(queryParam.getName(),"");
                    }else {
                        finalQueryMap.put(queryParam.getName(), String.valueOf(value));
                    }
//                    finalQueryMap.put(queryParam.getName(), String.valueOf(queryParam.getActualValue()));
                }
            }
        }

        ApiDefinition apiDefinition = paramDTO.getApiDefinition();

        //组装接口path
        String apiUrl = apiDefinition.getUrl();
        Map<String, String> pathParamValueMap = new HashMap<>();
        List<CaseDataWithActualVO> pathActualVOList = actualVOList.stream().filter(item -> "path".equals(item.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(pathActualVOList)) {
            CaseDataWithActualVO pathActualVO = pathActualVOList.get(0);
            List<CaseDataWithActualVO> pathParams = pathActualVO.getChildren();
            for (CaseDataWithActualVO pathParam : pathParams) {
                if (pathParam.getActualValue() != null) {
                    pathParamValueMap.put(pathParam.getName(), String.valueOf(pathParam.getActualValue()));
                }
            }
        }
        String apiPath = EngineStringUtils.replaceApiPath(apiUrl, pathParamValueMap);

        //组装body，特别关注参数类型为items、array等情况
        //请求body可能需要类型转换，例如：type=boolean, integer, float
        JSONObject body = new JSONObject();
        List<CaseDataWithActualVO> bodyActualVOList = actualVOList.stream().filter(item -> "body".equals(item.getName())).collect(Collectors.toList());
        CaseDataWithActualVO bodyActualDataVO = null;
        if (CollectionUtils.isNotEmpty(bodyActualVOList)) {
            CaseDataWithActualVO bodyActualVO = bodyActualVOList.get(0);
            bodyActualDataVO = bodyActualVO;
            //body是array或者是object，然后直接设置
            if (bodyActualDataVO != null && bodyActualVO.getActualValue() != null) {
                if("array".equals(bodyActualVO.getType())){
                    if(bodyActualVO.getActualValue()!=null){
                        //需要反序列化为数组存储，不然一律为字符串类型
                        Object actualValue = bodyActualVO.getActualValue();
                        //数组不能设置为[EMPTY]=“”
                        body.put("ITEMS",NULL_SYMBOL.equals(actualValue)?null:JSON.parseArray(String.valueOf(actualValue)));
                       /* JSONArray arrayBody = JSON.parseArray(bodyActualDataVO.getParamValue());
                        body.put("ITEMS",arrayBody );*/
                    }
                }else if("object".equals(bodyActualVO.getType())||"map".equals(bodyActualVO.getType())){
                        //考虑[NULL]
                    if(bodyActualVO.getActualValue()!=null){
                        //需要反序列化为数组存储，不然一律为字符串类型
                        Object actualValue = bodyActualVO.getActualValue();
                        //对象不能设置为[EMPTY]=“”
//                        body=JSON.parseObject(bodyActualDataVO.getParamValue());
                        body=NULL_SYMBOL.equals(actualValue)?null:JSON.parseObject(String.valueOf(actualValue));
                    }

                }

            } else {
                List<CaseDataWithActualVO> bodyParams = bodyActualVO.getChildren();
                if (CollectionUtils.isNotEmpty(bodyParams)) {
                    body = this.buildObjectBody(bodyParams);
                }
            }
        }

        ApiRequestInfo apiRequestInfo = new ApiRequestInfo();
        apiRequestInfo.setRunLogId(paramDTO.getRunLogId());
        apiRequestInfo.setCaseId(paramDTO.getCaseId());
        apiRequestInfo.setEnv(paramDTO.getEnv());

        apiRequestInfo.setHost(host);
        apiRequestInfo.setPath(apiPath);
        apiRequestInfo.setMethod(apiDefinition.getMethod());
        apiRequestInfo.setHeader(finalHeadMap);
        apiRequestInfo.setQuery(finalQueryMap);
        if (bodyActualDataVO == null||body==null) {
            //该接口没有请求body
            Request request = HttpClientUtils.buildHttpRequest(host, apiPath, apiDefinition.getMethod(), finalHeadMap,
                    finalQueryMap, null);
            apiRequestInfo.setReqBody(null);
            apiRequestInfo.setRequest(request);
            this.setResult(apiRequestInfo);
            return apiRequestInfo;
        }
        if ("object".equals(bodyActualDataVO.getType())) {
            // AI生成用例
            String stringBody =  this.generateJsonByAI(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue), finalHeadMap,paramDTO, apiDefinition);
            log.info("AI生成后的Json报文1={}", stringBody);
            Request request = HttpClientUtils.buildHttpRequest(host, apiPath, apiDefinition.getMethod(), finalHeadMap,
                    finalQueryMap, stringBody);
            apiRequestInfo.setReqBody(stringBody);
            apiRequestInfo.setRequest(request);

            this.setResult(apiRequestInfo);
            return apiRequestInfo;
        }
        //请求body为array
        if ("array".equals(bodyActualDataVO.getType())) {
            //1、如果array为空
            if(body.get("ITEMS")==null){
                Request request = HttpClientUtils.buildHttpRequest(host, apiPath, apiDefinition.getMethod(), finalHeadMap,
                        finalQueryMap, null);
                apiRequestInfo.setReqBody(null);
                apiRequestInfo.setRequest(request);

            }else {
                JSONArray finalResult = body.getJSONArray("ITEMS");
                // AI生成用例

                String stringBody = this.generateJsonByAI(JSON.toJSONString(finalResult, SerializerFeature.WriteMapNullValue), finalHeadMap,paramDTO, apiDefinition);
                log.info("AI生成后的Json报文2={}", stringBody);
                Request request = HttpClientUtils.buildHttpRequest(host, apiPath, apiDefinition.getMethod(), finalHeadMap,
                        finalQueryMap, stringBody);
                apiRequestInfo.setReqBody(stringBody);
                apiRequestInfo.setRequest(request);
            }
            this.setResult(apiRequestInfo);
            return apiRequestInfo;
        }
        // AI生成用例
        String stringBody = this.generateJsonByAI(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue), finalHeadMap,paramDTO, apiDefinition);
        log.info("AI生成后的Json报文3={}", stringBody);
        Request request = HttpClientUtils.buildHttpRequest(host, apiPath, apiDefinition.getMethod(), finalHeadMap,
                finalQueryMap, stringBody);
        apiRequestInfo.setReqBody(stringBody);
        apiRequestInfo.setRequest(request);
        this.setResult(apiRequestInfo);
        return apiRequestInfo;
    }


    //将op=del的字段值设为null
    private void filterDelParam(CaseDataWithActualVO actualVO) {

        String name=actualVO.getOp()==null?null:actualVO.getOp().name();
        if(OpType.DEL.name().equals(name)){
            actualVO.setActualValue(null);
        }
        List<CaseDataWithActualVO> children = actualVO.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            for (CaseDataWithActualVO child : children) {
                filterDelParam(child);
            }
        }
    }
    @Override
    protected void saveResult(BuildRequestParamDTO paramDTO) {
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(paramDTO.getRunLogId());
        runStep.setType(RunStepEnum.BUILD_REQUEST.getCode());
        Long[] runTime = this.getRunTime();
        runStep.setRunStart(runTime[0]);
        runStep.setRunEnd(runTime[1]);
        runStep.setRunDuration(runTime[1] - runTime[0]);
        runStep.setRunStatus(RunStatusEnum.SUCCESS.getCode());
        runStep.setRunResult(SUCCESS_CN);
        if (this.getException() != null) {
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getException().getMessage());
        }
        log.info("保存请求组装步骤信息, caseId={}, runLogId={}", paramDTO.getCaseId(), paramDTO.getRunLogId());
        caseRunStepService.save(runStep);
        //保存组装后的请求报文
        ApiRequestInfo requestInfo = this.getResult();
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(paramDTO.getRunLogId());
        logDetail.setType(LogDetailTypeEnum.REQ_BYTE.getCode());

        String url = this.generateUrl(requestInfo.getHost(), requestInfo.getPath(), requestInfo.getQuery());
        ApiReqLogContent apiReqLogContent = new ApiReqLogContent();
        apiReqLogContent.setUrl(url);
        apiReqLogContent.setHeader(requestInfo.getHeader());
        apiReqLogContent.setPath(requestInfo.getPath());
        apiReqLogContent.setQuery(requestInfo.getQuery());
        apiReqLogContent.setReqBody(requestInfo.getReqBody());
        logDetail.setContent(JSON.toJSONString(apiReqLogContent));
        log.info("保存组装后的请求报文,caseId={},runLogId={}", paramDTO.getCaseId(), paramDTO.getRunLogId());
        runLogDetailService.saveContentToOss(logDetail);

    }

    /** 构造完成的url，包括host+path+query */
    private String generateUrl(String host, String path, Map<String, String> queryParam) {
        String base = host + path;
        List<String> queryList = new ArrayList<>();
        if (queryParam != null && !queryParam.isEmpty()) {
            queryParam.forEach((key, value) -> {
                if (StringUtils.isNotEmpty(key) && StringUtils.isNotEmpty(value)) {
                    queryList.add(key + "=" + value);
                }
            });
        }
        if (CollectionUtils.isEmpty(queryList)) {
            return base;
        }
        return base + "?" + String.join("&", queryList);
    }

    /** 请求body类型为object, 组装最终的请求body */
    public JSONObject buildObjectBody(List<NestedParameter> parameters, Map<String, Object> paramKeyAndValueMap) {
        JSONObject result = new JSONObject();
        for (NestedParameter parameter : parameters) {
            if (CollectionUtils.isEmpty(parameter.getChildren())) {
                //基本类型
                Object value = paramKeyAndValueMap.get(parameter.getKey());
                //参数值设置null，特殊处理
                if (NULL_SYMBOL.equals(value)) {
                    result.put(parameter.getName(), null);
                } else {
                    result.put(parameter.getName(), value);
                }
            } else if ("array".equals(parameter.getType()) && CollectionUtils.isNotEmpty(parameter.getChildren())) {
                List<NestedParameter> children = parameter.getChildren();
                NestedParameter item = children.get(0);
                List<NestedParameter> itemChild = item.getChildren();
                JSONArray jsonArray = new JSONArray();
                JSONObject childObject = buildObjectBody(itemChild, paramKeyAndValueMap);
                jsonArray.add(childObject);
                result.put(parameter.getName(), jsonArray);
            } else {
                JSONObject childObject = buildObjectBody(parameter.getChildren(), paramKeyAndValueMap);
                result.put(parameter.getName(), childObject);
            }
        }
        return result;
    }


    /** 请求body类型为object, 组装最终的请求body */
    public JSONObject buildObjectBody(List<CaseDataWithActualVO> actualVOList) {
        JSONObject result = new JSONObject(true);
        JSONArray itemArray = new JSONArray();
        for (CaseDataWithActualVO actualVO : actualVOList) {
            //1、孩子为空是基本类型，放在else判断
            /*if (CollectionUtils.isEmpty(actualVO.getChildren())) {
                //基本类型
                Object value = actualVO.getActualValue();
                //参数值设置null，特殊处理
                if (value != null) {
                    Object value2 = NULL_SYMBOL.equals(value) ? null :(EMPTY_SYMBOL.equals(value)? "" : value);
                    result.put(actualVO.getName(), value2);
                    if ("ITEMS".equals(actualVO.getName()) && value2 != null) {
                        itemArray.add(value2);
                    }
                }
            }*/
            if ("array".equals(actualVO.getType()) && CollectionUtils.isNotEmpty(actualVO.getChildren())) {

                //2、检查是否数组有值
                Object value = actualVO.getActualValue();
                if(value!=null){
                    //需要反序列化为数组存储，不然一律为字符串类型
                    //result.put(actualVO.getName(),JSON.parseObject(actualVO.getParamValue(),List.class));
                    result.put(actualVO.getName(),NULL_SYMBOL.equals(value)? null :JSON.parseArray(String.valueOf(value)));
                    continue;
                }
                //数组的item
                List<CaseDataWithActualVO> children = actualVO.getChildren();
                JSONArray jsonArray = new JSONArray();
                for (CaseDataWithActualVO item : children) {
                    if (CollectionUtils.isEmpty(item.getChildren())) {
                        //说明array中为基本类型，例如：int、string等。
                        // array类型，但其中又没有填写输入值，则不组装该字段。避免出现该情况: ids: [null] [EMPTY]
                        //array中为基本类型，当item为null,则不加入该项，避免出现该情况, ids:[1, null]
                        if (EMPTY_SYMBOL.equals(item.getActualValue())) {
                            jsonArray.add("");
                        }else if(item.getActualValue() != null && !NULL_SYMBOL.equals(item.getActualValue())){
                            jsonArray.add(item.getActualValue());
                        }
                    } else {
                        //item的name为“ITEMS”，循环的直接是“ITEMS”的children
                        //此处，从调用函数的入口那里可以进行优化，进入方法就判断是否有值

                        //如果数组的孩子item是对象，数组还是数组的概率小
                        if("array".equals(item.getType())){
                            Object actualValue = item.getActualValue();
                            if(actualValue!=null){
                                //需要反序列化为数组存储，不然一律为字符串类型
                                JSONArray arrayItem = NULL_SYMBOL.equals(actualValue)?null:JSON.parseArray(String.valueOf(actualValue));
                                jsonArray.add(arrayItem);
                                continue;
                            }
                        }else if("object".equals(item.getType())){

                            if(item.getActualValue()!=null){
                                //需要反序列化为数组存储，不然一律为字符串类型
//                                JSONObject objItem = JSON.parseObject(item.getParamValue());
                                JSONObject objItem = NULL_SYMBOL.equals(item.getActualValue())?null:JSON.parseObject(String.valueOf(item.getActualValue()));
                                jsonArray.add(objItem);
                                continue;
                            }

                        }
                        //又循环数组的孩子了
                        List<CaseDataWithActualVO> itemChild = item.getChildren();
                        JSONObject childObject = buildObjectBody(itemChild);
                        if (childObject != null && !childObject.isEmpty()) {
                            //当childObject为空，不加入数组中
                            jsonArray.add(childObject);
                        }
                    }
                }
                //数组不为空，才组装json
                if (!jsonArray.isEmpty()) {
                    result.put(actualVO.getName(), jsonArray);
                }

                //---start Map -------------------------------
            } else if ("map" .equals(actualVO.getType())&& CollectionUtils.isNotEmpty(actualVO.getChildren())) {

                //1、检查是否map有值
                Object value = actualVO.getActualValue();
                if(value!=null){
                    //map:{} 对象
                    value=NULL_SYMBOL.equals(value)? null :JSON.parseObject(String.valueOf(value));
                    result.put(actualVO.getName(),value);
                    continue;
                }
                JSONObject resultMap = new JSONObject(true);

                //map 的item 所在的节点
                List<CaseDataWithActualVO> childrenItem = actualVO.getChildren();
                List<CaseDataWithActualVO> children=null;
                //map也是一个item
                JSONArray mapItemArray = new JSONArray();
                //老逻辑，稳定后可删除该段逻辑，key,value
                //childrenItem.get(0).getChildren()==null

                if(CollectionUtils.isNotEmpty(childrenItem)&&childrenItem.size()==2){
                    children=childrenItem;
                    //key
                    CaseDataWithActualVO itemKeyVO = children.get(0);

                    //value
                    CaseDataWithActualVO itemValueVO = children.get(1);

                    //当存在KEY，VALUE颠倒时
                    if("KEY".equals(itemValueVO.getName()) && "VALUE".equals(itemKeyVO.getName())){
                        CaseDataWithActualVO temp=itemKeyVO;
                        itemKeyVO=itemValueVO;
                        itemValueVO=temp;

                    }

                    if(itemKeyVO.getChildren()==null){
                        Object keyActualValue = itemKeyVO.getActualValue();
                        keyActualValue= EMPTY_SYMBOL.equals(keyActualValue)? "" :keyActualValue;
                        if(keyActualValue==null){
                            continue;
                        }

                        if(CollectionUtils.isEmpty(itemValueVO.getChildren())){
                            //value为常值
                            Object valueActualValue = itemValueVO.getActualValue();
                            valueActualValue= EMPTY_SYMBOL.equals(keyActualValue)? "" :(NULL_SYMBOL.equals(valueActualValue)?null:valueActualValue);
                            resultMap.put(String.valueOf(keyActualValue),valueActualValue);
                        }else{
                            //当itemValueVO为数组时，itemValueVO.getChildren() 为ITEMS
                            //当itemValueVO为object，itemValueVO.getChildren()为属性列表
                            JSONObject jsonObject = buildObjectBody(itemValueVO.getChildren());
                            if("array".equals(itemValueVO.getType())){
                                if(jsonObject!=null&&!jsonObject.isEmpty()){
                                    if(jsonObject.get("ITEMS")!=null){
                                        JSONArray finalResult = jsonObject.getJSONArray("ITEMS");
                                        resultMap.put(String.valueOf(keyActualValue),finalResult);
                                    }else {
                                        resultMap.put(String.valueOf(keyActualValue),null);
                                    }
                                }else {
                                    resultMap.put(String.valueOf(keyActualValue),null);
                                }
                            }else {
                                resultMap.put(String.valueOf(keyActualValue),jsonObject);
                            }

                        }
                    }

                }
                //新逻辑 key,value被包裹在item里
                if(CollectionUtils.isNotEmpty(childrenItem)&&CollectionUtils.isNotEmpty(childrenItem.get(0).getChildren())&&childrenItem.get(0).getChildren().size()==2){
                    //多个item
                    children=childrenItem;
                    JSONObject itemJsonObject = buildObjectBody(children);
                    if(itemJsonObject.get("ITEMS")!=null){
                       mapItemArray = itemJsonObject.getJSONArray("ITEMS");
                       for(Object o:mapItemArray){
                           String jsonString = JSON.toJSONString(o);
                           JSONObject jsonObject = JSON.parseObject(jsonString);
                           Object key_1 = jsonObject.get("KEY");
                           Object value_1 = jsonObject.get("VALUE");
                           if(key_1!=null){
                               resultMap.put(String.valueOf(key_1),value_1);
                           }
                       }
                    }else {
//                        resultMap.put(String.valueOf(keyActualValue),null);
                    }

                }

                if(resultMap != null && !resultMap.isEmpty()){
                    result.put(actualVO.getName(),resultMap);
                }

                //---end Map -------------------------------
            } else {

                //基本类型的判断，搬下来
                Object value = actualVO.getActualValue();
                if (value != null) {
                    Object value2=null;
                    if("object".equals(actualVO.getType())){
                        if(NULL_SYMBOL.equals(value)){
                            value2=null;
                        } else if (EMPTY_SYMBOL.equals(value)) {
                            value2="";
                        } else {
                            //请求参数中存在泛型：类型为Object,但没属性
                            // {}、[]、基本类型
                            try {
                                value2 = JSON.parseObject(String.valueOf(value));
                            }catch (Exception e){
                                try{
                                    value2 = JSON.parseArray(String.valueOf(value));
                                }catch (Exception e1){
                                    value2=getValueByType(value,actualVO.getType());
                                }

                            }
                        }
                    }else {
                        //基本类型
                        value2 = NULL_SYMBOL.equals(value) ? null :(EMPTY_SYMBOL.equals(value)? "" : getValueByType(value,actualVO.getType()));
                    }
                    result.put(actualVO.getName(), value2);
                    if ("ITEMS".equals(actualVO.getName()) && value2 != null) {
                        itemArray.add(value2);
                    }
                    continue;
                }
                if (CollectionUtils.isEmpty(actualVO.getChildren())) {
                    //是基本类型，但没有ActualValue
                    continue;
                }

                //3、数组的子节点或者是object
                //为object,检查对象是否有值
             /*   if("object".equals(actualVO.getType())){
                    //检查是否数组有值
                    Object value = actualVO.getActualValue();
                    if(value!=null){
                        result.put(actualVO.getName(),NULL_SYMBOL.equals(value)?null:JSON.parseObject(String.valueOf(value)));
                        continue;
                    }
                }*/
                if ("ITEMS".equals(actualVO.getName())) {
                    JSONObject childObject = buildObjectBody(actualVO.getChildren());
                    if (childObject != null && !childObject.isEmpty()) {
                        //当childObject为空，不加入数组中
                        itemArray.add(childObject);
                    }
                } else {
                    JSONObject childObject = buildObjectBody(actualVO.getChildren());
                    if(childObject != null && !childObject.isEmpty()){
                        result.put(actualVO.getName(), childObject);
                    }
                }

            }
        }
        if (!itemArray.isEmpty()) {
            result.put("ITEMS", itemArray);
        }
        log.info("请求报文的组装结果: {}",result);
        return result;
    }


    public static Object getValueByType(Object value,String type){
        //整形的：int、integer、long、float、double、decimal、number
        if(("integer".equals(type)||"int".equals(type))&&String.valueOf(value).length()!=0){
            return Integer.valueOf(String.valueOf(value));
        } else if ("long".equals(type)&&String.valueOf(value).length()!=0) {
            return Long.valueOf(String.valueOf(value));
        }else if ("float".equals(type)&&String.valueOf(value).length()!=0){
            return Float.valueOf(String.valueOf(value));
        } else if ("double".equals(type)&&String.valueOf(value).length()!=0) {
            return Double.valueOf(String.valueOf(value));
        } else if ("decimal".equals(type)&&String.valueOf(value).length()!=0) {
            return new BigDecimal(String.valueOf(value));
        } else if ("boolean".equals(type)||"Boolean".equals(type)) {
            return Boolean.valueOf(String.valueOf(value));
        } else {
            return value;
        }

    }

    /**
     * 接口请求数据 + 接口定义 通过AI -> 生成JSON
     * @return json
     */
    @Transactional(rollbackFor = Exception.class)
    public String generateJsonByAI(String reqBody, Map<String, String> finalHeadMap,BuildRequestParamDTO paramDTO, ApiDefinition apiDefinition) {

        if (!Objects.equals(paramDTO.getGenerateId(), paramDTO.getCaseId())) {
            return reqBody;
        }

        //查询ai_generate_fuzzing_reqdo表中的记录，如果last_id=-1代表为基准用例，不是AI生成的
        AiGenerateFuzzingReqDO baseCase = aiGenerateFuzzingReqService.findBaseCase(paramDTO.getRunLogId(), paramDTO.getTaskId(), paramDTO.getCaseId(),1, -1);
        log.info("baseCase={}", baseCase);
        if(baseCase!=null && StringUtils.isNotEmpty(baseCase.getFuzzingId())){
            finalHeadMap.put("X-CaseId", baseCase.getFuzzingId());
            baseCase.setStatus(0);//已使用
            baseCase.setReqContent(reqBody);
            aiGenerateFuzzingReqMapper.updateByPrimaryKey(baseCase);
            return reqBody;
        }

        String result = "";
        // 先去表里查找
        AiGenerateFuzzingReqDO aiGenerateFuzzingReqDO=aiGenerateFuzzingReqService.findOne(paramDTO.getRunLogId(), paramDTO.getTaskId(), paramDTO.getCaseId(), null,1);
        // 没找到，则去AI生成
        if (aiGenerateFuzzingReqDO != null) {
            //1.1.header中，如果是AI生成的，则需要给请求头中添加X-caseId=uuid
            if (Objects.equals(paramDTO.getGenerateId(), paramDTO.getCaseId())) {
                // uuid
                finalHeadMap.put("X-CaseId", aiGenerateFuzzingReqDO.getFuzzingId());
            }
            result = aiGenerateFuzzingReqDO.getReqContent();
            aiGenerateFuzzingReqDO.setStatus(0);
            log.info("aiGenerateFuzzingReqDO：{}", aiGenerateFuzzingReqDO);
            aiGenerateFuzzingReqMapper.updateByPrimaryKey(aiGenerateFuzzingReqDO);

        } else {
            try {
                if (apiDefinition != null) {
                    Map<String, String> input = new HashMap<>();
                    ApiDefinition apiDefinitionRemoveResp = new ApiDefinition();
                    BeanUtils.copyProperties(apiDefinition, apiDefinitionRemoveResp);
                    apiDefinitionRemoveResp.setResponse(null);
                    input.put("originalBody", reqBody);
                    input.put("apiDefinition", JSON.toJSONString(apiDefinitionRemoveResp, SerializerFeature.WriteMapNullValue));
                    input.put("generateCasesNum", String.valueOf(configs.getAgentConfigVO().getGenerateCaseNum()));
                    input.put("generateParamsNum", String.valueOf(configs.getAgentConfigVO().getGenerateParamNum()));
                    String arrayGenerateResp = aiAssistantUtils.executeAgent(configs.getAgentConfigVO().getAgentId(), configs.getAgentConfigVO().getAiAgentUrl(), input);
                    if (arrayGenerateResp != null) {
                        List<String> arrayGenerateRespList = JSONArray.parseArray(arrayGenerateResp, String.class);
                        result = arrayGenerateRespList.get(0);
                        arrayGenerateRespList.remove(0);

                        //1.1.header中，如果是AI生成的，则需要给请求头中添加X-caseId=uuid
                        String fuzzingId=UUID.randomUUID().toString();

                        if (Objects.equals(paramDTO.getGenerateId(), paramDTO.getCaseId())) {
                            // uuid
                            finalHeadMap.put("X-CaseId", fuzzingId);
                        }
                        //获取run_log_id
                        TaskCaseRunLog taskCaseRunLog =  taskCaseRunLogService.getById(paramDTO.getRunLogId());
                        if(taskCaseRunLog == null){
                            throw new RuntimeException("找不到用例执行记录信息");
                        }

                        //除去当前run_log_id记录的其他用例执行记录按id升序，第一个为基准用例的run_log记录
                        List<TaskCaseRunLog> runLogs =  taskCaseRunLogService.getByParentLogId(taskCaseRunLog.getParentRunLogId(), paramDTO.getTaskId(), paramDTO.getCaseId(), paramDTO.getRunLogId());
                        if(configs.getAgentConfigVO().getGenerateCaseNum()>1 && runLogs == null){
                            throw new RuntimeException("找不到其他批量用例执行记录信息");
                        }
                        List<Long> runLogIds = runLogs.stream().map(TaskCaseRunLog::getId).collect(Collectors.toList());
                        int index = runLogIds.indexOf(paramDTO.getRunLogId());
                        //index 为当前元素位置，index-1为基准用例位置
                        if(index == -1||index-1==-1){
                            throw new RuntimeException("找不到当前用例执行记录信息");
                        }
                        Long baseRunLogId =runLogIds.get(index-1);
                        List<Long> needRunLogIds = runLogIds.subList(index + 1, runLogIds.size());
                        //查找AI表的基准Id
                        AiGenerateFuzzingReqDO baseCase0 = aiGenerateFuzzingReqService.findBaseCase(baseRunLogId, paramDTO.getTaskId(), paramDTO.getCaseId(), 0, null);
                        if(baseCase0==null){
                            throw new RuntimeException("找不到ai_generate_fuzzing_reqdo表的基准用例记录信息");
                        }
                        //单独保存第一个条生成的结果并落表
                        AiGenerateFuzzingReqDO aiGenerateFuzzingReq0 = new AiGenerateFuzzingReqDO();
                        aiGenerateFuzzingReq0.setReqContent(result);
                        aiGenerateFuzzingReq0.setTaskId(paramDTO.getTaskId());
                        aiGenerateFuzzingReq0.setFuzzingId(fuzzingId);
                        aiGenerateFuzzingReq0.setCaseId(paramDTO.getCaseId());
                        aiGenerateFuzzingReq0.setRunLogId(paramDTO.getRunLogId());
                        aiGenerateFuzzingReq0.setLastId(baseCase0.getId());//基准用例的Id
                        aiGenerateFuzzingReq0.setStatus(0);
                        aiGenerateFuzzingReqMapper.save(aiGenerateFuzzingReq0);
                        Long lastId = aiGenerateFuzzingReq0.getId();

                        log.info("AI生成的结果: {}", arrayGenerateRespList);

                        for (String arrayGenerateRespItem : arrayGenerateRespList) {
                            AiGenerateFuzzingReqDO aiGenerateFuzzingReq = new AiGenerateFuzzingReqDO();
                            aiGenerateFuzzingReq.setReqContent(arrayGenerateRespItem);
                            aiGenerateFuzzingReq.setTaskId(paramDTO.getTaskId());
                            aiGenerateFuzzingReq.setFuzzingId(UUID.randomUUID().toString());
                            aiGenerateFuzzingReq.setCaseId(paramDTO.getCaseId());
                            aiGenerateFuzzingReq.setRunLogId(needRunLogIds.get(0));
                            aiGenerateFuzzingReq.setLastId(lastId);
                            aiGenerateFuzzingReqMapper.save(aiGenerateFuzzingReq);
                            lastId = aiGenerateFuzzingReq.getId();
                            needRunLogIds.remove(0);
                        }
                    } else {
                        log.warn("AI调用失败,arrayGenerateResp");
                    }
                }
            } catch (Exception e) {
                log.warn("AI调用失败", e);
                throw new HTestEngineException("AI调用失败，请联系API平台管理员");
            }
        }
        return result;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.BUILD_REQUEST, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.BUILD_REQUEST.getCode();
    }

    public static void main(String[] args) throws Exception {
        String filePath = "/Users/admin/Downloads/a_download/build_request - 副本.json";
        String str = FileUtils.readFileToString(new File(filePath), Charset.defaultCharset());
        List<CaseDataWithActualVO> actualVOList = JSON.parseArray(str, CaseDataWithActualVO.class);
//        JSONObject jsonObject = buildObjectBody(actualVOList);
//        System.out.println(JSON.toJSONString(jsonObject, SerializerFeature.WriteMapNullValue));
    }
}
