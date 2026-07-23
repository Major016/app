package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.SetItemsReq;
import cn.caijiajia.htestauto.common.req.SetItemsValueReq;
import cn.caijiajia.htestauto.common.req.SetParamDefaultReq;
import cn.caijiajia.htestauto.common.req.SetParamValueV2Req;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamDefaultReq;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamValueReq;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamValueV2Req;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.common.vo.EntryParamValue;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.domain.StandardMockRespData;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.dto.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.api.def.ApiResp;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.OperateTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.StandardMockRespDataMapper;
import cn.caijiajia.htestauto.service.EntryInfoParamService;
import cn.caijiajia.htestauto.service.TestEntityService;
import cn.caijiajia.htestauto.service.handle.AssembleRespHandle;
import cn.caijiajia.htestauto.service.handle.BuildRespHandle;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import cn.caijiajia.htestauto.utils.MockRespDataUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.htestauto.service.parse.VariableParse.MOCK_SCENE_REQ_REDIS_KEY_FORMAT;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/18 17:25
 **/
@Service
@Slf4j
public class MockRespDataService {

    @Resource
    private TestEntityService testEntityService;

    @Resource
    private EntryInfoParamService entryInfoParamService;

    @Resource
    private StandardMockRespDataMapper  standardMockRespDataMapper;

    @Resource
    private StandardMockSceneService standardMockSceneService;

    @Resource
    private BuildRespHandle buildRespHandle;

    @Resource
    private AssembleRespHandle assembleRespHandle;

    @Resource
    private RedisUtils redisUtils;


    private static final String NULL_SYMBOL = "[NULL]";


    //获取API响应json数据
    public ApiRespInfo getApiRespData(Long sceneId, String env, MockRespRequest mockRespRequest, String sourceType) {

        //String mockRequest="{\"appName\":\"htestengine\",\"clearUrl\":\"/htestauto/standard/mock/config/get/1/22/htestengine/test/get/mock/1\",\"context\":\"htestengine\",\"env\":\"sit\",\"headers\":{\"x-b3-parentspanid\":\"c957136686b0be8f\",\"x-b3-traceid\":\"c957136686b0be8f\",\"x-b3-spanid\":\"e9a1a5f0e5305b0f\",\"x-b3-sampled\":\"1\",\"host\":\"htestauto.apps01.ali-bj-sit03.shuheo.net\",\"dt-collect-skip\":\"true\",\"x-forwarded-for\":\"172.19.14.100\",\"accept-encoding\":\"gzip\",\"accept\":\"*/*\",\"user-agent\":\"okhttp/3.14.3\"},\"method\":\"GET\",\"parameterMap\":{\"name\":[\"张三\"],\"age\":[\"18\"],\"r_a\":[\"10.200.13.68\"],\"r_e\":[\"htestdemo\"],\"r_i\":[\"01c25b19-a7d8-494e-bdd9-7e031266ca27.W.1\"]},\"url\":\"/htestauto/standard/mock/config/get/1/22/htestengine/test/get/mock/1\"}\n";

        //测试，将resp存入redis
        //redisUtils.setCaseParamValue(String.format(MOCK_SCENE_REQ_REDIS_KEY_FORMAT, sceneId), mockRequest);

        //编译响应参数，解析复杂数据类型，获取实际值
        List<CaseDataWithActualVO> caseDataWithActualVOS = buildRespHandle.buildResp(sceneId, env, mockRespRequest, sourceType);

        //组装响应为json格式

        return assembleRespHandle.assembleResp(sceneId, caseDataWithActualVOS);
    }


    public List<CaseDataVO> getMockApiRespData(Long sceneId, String env){

        if (Objects.isNull(sceneId)) {
            throw new HTestAutoException("场景ID不能为空！");
        }
        //0、根据sceneId获取场景信息，得到source：0:API平台|1:自定义
        StandardMockSceneDetail mockSceneDetail = standardMockSceneService.getStandardMockSceneDetail(sceneId);
        if (Objects.isNull(mockSceneDetail)) {
            throw new HTestAutoException("该Mock场景不存在！");
        }
        //1、API平台
        if (mockSceneDetail.getSource() != 0) {
            throw new HTestAutoException("该Mock场景响应来源不是API平台！");
        }

        if(mockSceneDetail.getEntityId()==null){
            throw new HTestAutoException("该Mock场景响应接口Id为null！");
        }

        if(StringUtils.isEmpty(mockSceneDetail.getEntityVersion())){
            throw new HTestAutoException("该Mock场景响应接口版本为null！");
        }

        //String env = EnvEnum.SIT.name();

        //0、获取resp_data的数据
        List<CaseDataVO> result=new ArrayList<>();
        //查询respData的值
        List<StandardMockRespData> mockRespDataList = this.getBySceneId(sceneId, null);
        //获取mockRespData表的所有值Map,key去重
        Map<String, StandardMockRespData> paramKeyMap = mockRespDataList.stream()
                .filter(mockRespData -> StringUtils.isNotEmpty(mockRespData.getParamKey()))
                .collect(Collectors.toMap(StandardMockRespData::getParamKey, Function.identity(), (i, j) -> i));
        //parentKey对应的mockRespData列表，一组item的parentKey相同
        Map<String, List<StandardMockRespData>> parentKeyAndRespDataMap = mockRespDataList.stream()
                .filter(mockRespData -> StringUtils.isNotEmpty(mockRespData.getParentKey()))
                .collect(Collectors.groupingBy(StandardMockRespData::getParentKey));

        //parentKey为null对应的caseData列表,【基本类型，body为基本类型的array】
        Map<String, List<StandardMockRespData>> paramKeyMap2 = mockRespDataList.stream()
                .filter(mockRespData -> StringUtils.isEmpty(mockRespData.getParentKey()))
                .collect(Collectors.groupingBy(StandardMockRespData::getParamKey));

        //1、测试对象是接口，根据entityId获取接口定义信息
        ApiDefinition apiDefinition = testEntityService.convertToApiDefinition(mockSceneDetail.getEntityId(),mockSceneDetail.getEntityVersion());
        if(apiDefinition == null){
            throw new HTestAutoException("该Mock场景响应接口在API平台不存在，请核查！");
        }

        List<ApiResp> apiRespList = apiDefinition.getResponse();
        //List<CaseDataVO> result = new ArrayList<>(4);

        //httpCode,暂不需要
//        CaseDataVO respData = new CaseDataVO();
//        respData.setSceneId(sceneId);
//        respData.setEnv(env);
//        respData.setFromType(PassValueFromTypeEnum.REP_CODE.getCode());
//        respData.setName("httpCode");
//        //对服务端没用，只是为了前端展示
//        respData.setParamKey("httpCode");
//        respData.setType("integer");
//        //为httpcode赋值
//        StandardMockRespData httpCodeData = paramKeyMap.getOrDefault("httpCode", null);
//        if(httpCodeData != null){
//            respData.setParamValue(httpCodeData.getParamValue());
//        }
//        result.add(respData);

        //非参数化的响应header，做类型转换由EntryParam-》CaseDataVO
        //参数化的需要合并吗？header不需要
//        List<EntryParamVO> entryRespHeadParams = entryInfoParamService.getRespHeaderParams(mockSceneDetail.getEntryId());
//        List<CaseDataVO> entryRespHeadCaseDataList = new ArrayList<>(entryRespHeadParams.size());
//        entryRespHeadParams.forEach(entryParamVO -> {
//            CaseDataVO CaseDataVO = new CaseDataVO();
//            CaseDataVO.setSceneId(sceneId);
//            CaseDataVO.setParamKey(entryParamVO.getParamKey());
//            CaseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
//            CaseDataVO.setEnv(env);
//            CaseDataVO.setName(entryParamVO.getName());
//            CaseDataVO.setType("string");
//            CaseDataVO.setRequired(Boolean.TRUE);
//            CaseDataVO.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
//            //CaseDataVO.setParamValue(entryParamVO.getValue());
//            if (StringUtils.isNotEmpty(entryParamVO.getValue())) {
//                List<EntryParamValue> paramValueList = JSON.parseArray(entryParamVO.getValue(), EntryParamValue.class);
//                List<EntryParamValue> targetEnvValue = paramValueList.stream()
//                        .filter(entryParamValue -> env.equals(entryParamValue.getEnv()))
//                        .collect(Collectors.toList());
//                if (CollectionUtils.isNotEmpty(targetEnvValue)) {
//                    CaseDataVO.setParamValue(targetEnvValue.get(0).getValue());
//                }
//            }
//            entryRespHeadCaseDataList.add(CaseDataVO);
//        });
//        CaseDataVO headData = null;
        ApiResp firstResponse = apiRespList.get(0);
        List<CaseDataVO> dataChildren = firstResponse.getChildren();

//        if (CollectionUtils.isNotEmpty(dataChildren)) {
//            List<CaseDataVO> headDataList = dataChildren.stream().filter(CaseDataVO -> "header".equals(CaseDataVO.getName())).collect(Collectors.toList());
//            headData = CollectionUtils.isEmpty(headDataList) ? null : headDataList.get(0);
//        }

//        MockRespDataUtils.buildResParam(apiDefinition.getApiId(), mockSceneDetail.getId(), "SIT", "header",
//        paramKeyMap, headData, PassValueFromTypeEnum.REP_HEAD,  entryRespHeadCaseDataList,  new HashMap<String,String>());
//        if (headData != null && CollectionUtils.isNotEmpty(headData.getChildren())) {
//
//            //headData.getChildren() 是定义，需要填充值
//            //接口定义中存在
//            List<CaseDataVO> children01 = headData.getChildren();
//            MockRespDataUtils.buildCaseData(sceneId, env, children01, paramKeyMap, PassValueFromTypeEnum.REP_HEAD);
//            entryRespHeadCaseDataList.addAll(children01);
//            headData.setChildren(entryRespHeadCaseDataList);
//        } else if (CollectionUtils.isNotEmpty(entryRespHeadCaseDataList)) {
//            //接口定义中不存在header, 同时入口中存在header
//            CaseDataVO headData2 = new CaseDataVO();
//            headData2.setSceneId(sceneId);
//            headData2.setParamKey(EncryptUtils.geneMd5(apiDefinition.getApiId() + "/response/" + firstResponse.getCode() + "/header"));
//            headData2.setName("header");
//            headData2.setType("object");
//            headData2.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
//            headData2.setChildren(entryRespHeadCaseDataList);
//            headData = headData2;
//        }
//
//
//        if (headData != null) {
//            result.add(headData);
//        }

        List<CaseDataVO> bodyList = dataChildren.stream().filter(CaseDataVO -> "body".equals(CaseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bodyList)) {
            return result;
        }
        CaseDataVO bodyCaseData = null;
        bodyCaseData = bodyList.get(0);
        log.info("bodyCaseData:{}", bodyCaseData);

        //开始构建body
        //根据apiDef构建bodyCaseData
        List<CaseDataVO> bodyChildren = new ArrayList<>(64);
        if (bodyCaseData != null && CollectionUtils.isNotEmpty(bodyCaseData.getChildren())) {
            //获取当前时间戳
            Calendar calendar = Calendar.getInstance();
            long timestamp = calendar.getTimeInMillis();
            for (CaseDataVO caseDataVO : bodyCaseData.getChildren()) {
                if (Boolean.FALSE.equals(caseDataVO.getIsItems()) && CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    CaseDataVO caseDataVO1 = MockRespDataUtils.setRespDataV2(sceneId, env, paramKeyMap.get(caseDataVO.getParamKey()), caseDataVO, PassValueFromTypeEnum.REP_BODY);
                    List<CaseDataVO> children = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO child : caseDataVO.getChildren()) {
                        //如果是新增整个array 的item,最上层
                        //time为父节点的时间
                        if((Boolean.TRUE.equals(child.getIsItems()))){
                            String parentKey2 = caseDataVO.getParamSeq() == null ? caseDataVO.getParamKey() : caseDataVO.getParamKey() + "_" + caseDataVO.getParamSeq();
                            List<StandardMockRespData> subCaseDataList = parentKeyAndRespDataMap.getOrDefault(parentKey2, Collections.emptyList());
                            //如果item全都新增，则手动设置时间time
                            if (CollectionUtils.isEmpty(subCaseDataList)) {
                                StandardMockRespData caseData=new StandardMockRespData();
                                caseData.setParamSeq(timestamp);
                                caseData.setParentKey(caseDataVO.getParamKey());
                                children.addAll(buildReqBodyDataV3(sceneId, env, paramKeyMap,caseData, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndRespDataMap));
                            }else {
                                children.addAll(buildReqBodyDataV3(sceneId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndRespDataMap));
                            }
                        }else{
                            children.addAll(buildReqBodyDataV3(sceneId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndRespDataMap));
                        }

//                        children.addAll(buildReqBodyDataV3(caseId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
                    }
                    caseDataVO1.setChildren(children);
                    bodyChildren.add(caseDataVO1);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems())) {
                    //请求body直接就是数组形式
                    List<StandardMockRespData> itemDataList = paramKeyMap2.get(caseDataVO.getParamKey());
                    //如果是新增的item,则有api定义,无caseDate数据
                    if(CollectionUtils.isEmpty(itemDataList)){
                        if(!"object".equals(caseDataVO.getType())){
                            //为基本类型，则只保存item自己的一条
                            CaseDataVO itemDataVO = buildCaseDataFromApi(sceneId, env, caseDataVO, PassValueFromTypeEnum.REP_BODY, null,timestamp);
                            bodyChildren.add(itemDataVO);
                        }else {
                            //为object
                            CaseDataVO itemDataVO = buildCaseDataFromApi(sceneId, env, caseDataVO, PassValueFromTypeEnum.REP_BODY, null,timestamp);
                            List<CaseDataVO> children = new ArrayList<>();
                            for (CaseDataVO child : caseDataVO.getChildren()) {
                                List<CaseDataVO> childDataList = buildReqBodyDataV3(sceneId, env, paramKeyMap,null, child, caseDataVO.getParamKey(),timestamp , parentKeyAndRespDataMap);
                                children.addAll(childDataList);
                            }
                            itemDataVO.setChildren(children.stream().distinct().collect(Collectors.toList()));
                            bodyChildren.add(itemDataVO);
                        }
                        continue;
                    }
                    List<StandardMockRespData> sortItemDataList = itemDataList.stream().sorted(Comparator.comparing(StandardMockRespData::getParamSeq)).collect(Collectors.toList());
                    if (!"object".equals(caseDataVO.getType())) {
                        //为基本类型
                        sortItemDataList.forEach(itemData ->
                                bodyChildren.add(buildCaseDataV2(sceneId, env, paramKeyMap, itemData, caseDataVO, PassValueFromTypeEnum.REP_BODY))
                        );
                    } else {
                        //为object
                        for (StandardMockRespData itemData : sortItemDataList) {
                            CaseDataVO itemDataVO = buildCaseDataV2(sceneId, env, paramKeyMap, itemData, caseDataVO, PassValueFromTypeEnum.REP_BODY);
                            List<CaseDataVO> children = new ArrayList<>();
                            for (CaseDataVO child : caseDataVO.getChildren()) {
                                List<CaseDataVO> childDataList = buildReqBodyDataV3(sceneId, env, paramKeyMap,itemData, child, caseDataVO.getParamKey(), itemData.getParamSeq(), parentKeyAndRespDataMap);
                                children.addAll(childDataList);
                            }
                            itemDataVO.setChildren(children.stream().distinct().collect(Collectors.toList()));
                            bodyChildren.add(itemDataVO);
                        }
                    }
                } else {
                    bodyChildren.add(MockRespDataUtils.setRespDataV2(sceneId, env, paramKeyMap.get(caseDataVO.getParamKey()), caseDataVO, PassValueFromTypeEnum.REP_BODY));
                }
            }
            bodyCaseData.setChildren(bodyChildren);
            bodyCaseData.setSceneId(sceneId);
            bodyCaseData.setEnv(env);
            //body里需要设置ParamValue
            CaseDataVO bodyCaseDataVo = MockRespDataUtils.setRespDataV2(sceneId, env, paramKeyMap.get(bodyCaseData.getParamKey()), bodyCaseData, PassValueFromTypeEnum.REP_BODY);
            result.add(bodyCaseDataVo);
        }

        //result.add(bodyList.get(0));
        return result;

    }

    /**
     *
     * @param caseId
     * @param env
     * @param paramKeyMap
     * @param caseData   caseDataVO的父节点
     * @param caseDataVO  当前节点定义
     * @param parentKey
     * @param time
     * @param parentKeyMap
     * @return
     */
    private List<CaseDataVO> buildReqBodyDataV3(Long caseId, String env, Map<String, StandardMockRespData> paramKeyMap, StandardMockRespData caseData,
                                                CaseDataVO caseDataVO, String parentKey, Long time,
                                                Map<String, List<StandardMockRespData>> parentKeyMap) {
        //time为父节点的时间
        String parentKey2 = time == null ? parentKey : parentKey + "_" + time;

        //1、首先从caseData中找数据
        List<StandardMockRespData> subCaseDataList = parentKeyMap.getOrDefault(parentKey2, Collections.emptyList());
        List<StandardMockRespData> sortSubCaseDataList = subCaseDataList.stream().sorted(Comparator.comparing(StandardMockRespData::getParamSeq)).collect(Collectors.toList());
        //2、再从api接口定义中找一下数据
        //当time ！= null 则说明父节点【list<Object> item的parentKey=parentKey】是数组的item,
        // 此时，下一层节点应该是【list<Object> 的object的属性，那么他的parentKey=parentKey_time】
        if(time!=null){
            if(CollectionUtils.isNotEmpty(sortSubCaseDataList)){
                //如果api-caseDataVO.getParamKey定义了，caseData中没有，那么肯定是接口新增了参数
                List<StandardMockRespData> findCaseData = sortSubCaseDataList.stream().filter(d -> caseDataVO.getParamKey().equals(d.getParamKey())).collect(Collectors.toList());

                if (CollectionUtils.isEmpty(findCaseData)){
                    //可能被删了
                    CaseDataVO curDataVO = buildCaseDataFromApi(caseId, env,caseDataVO, PassValueFromTypeEnum.REP_BODY,parentKey, time);

                    if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
//                        CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REP_BODY);
                        List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                        for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                            Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                            //父节点 caseData
                            caseData= JavaBeanUtils.copyBean(curDataVO, StandardMockRespData.class);
                            List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, caseData, nestedParameter1,
                                    caseDataVO.getParamKey(), paramSeq2, parentKeyMap);
                            caseDataVOList.addAll(subCaseDataVO);
                        }
                        curDataVO.setChildren(caseDataVOList);
                        return ImmutableList.of(curDataVO);
                    }
//                    return ImmutableList.of(buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REP_BODY));
                    return ImmutableList.of(curDataVO);
                }
            }else {
                //item及子节点，caseData中都没有
                CaseDataVO curDataVO = buildCaseDataFromApi(caseId, env,caseDataVO, PassValueFromTypeEnum.REP_BODY,parentKey, time);
                if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                        Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                        //父节点 caseData
                        caseData= JavaBeanUtils.copyBean(curDataVO, StandardMockRespData.class);
                        List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, caseData, nestedParameter1,
                                caseDataVO.getParamKey(), paramSeq2==null?time:paramSeq2, parentKeyMap);
                        caseDataVOList.addAll(subCaseDataVO);
                    }
                    curDataVO.setChildren(caseDataVOList);
                    return ImmutableList.of(curDataVO);
                }
                return ImmutableList.of(curDataVO);

            }
        }

        if (CollectionUtils.isNotEmpty(sortSubCaseDataList)) {

            List<CaseDataVO> dataVOList = new ArrayList<>();
            //先拿掉time!=null的，注释的部分删了
            for (StandardMockRespData data : sortSubCaseDataList) {
                if (!caseDataVO.getParamKey().equals(data.getParamKey())) {
                    continue;
                }
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, caseDataVO, PassValueFromTypeEnum.REP_BODY);

                if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                        List<StandardMockRespData> dataList = parentKeyMap.get(parentKey2);
                        StandardMockRespData targetData = dataList.stream().filter(caseData1 -> caseDataVO.getParamKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);

                        List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, targetData, nestedParameter1,
                                caseDataVO.getParamKey(), data.getParamSeq(), parentKeyMap);
                        caseDataVOList.addAll(subCaseDataVO);
                    }
                    curDataVO.setChildren(caseDataVOList);
                    dataVOList.add(curDataVO);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && !"object".equals(caseDataVO.getType())) {
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, caseDataVO, PassValueFromTypeEnum.REP_BODY);
                    dataVOList.add(curDataVO);
                } else {
                    List<StandardMockRespData> dataList = parentKeyMap.get(parentKey2);
                    StandardMockRespData targetData = dataList.stream().filter(caseData1 -> caseDataVO.getParamKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, targetData, caseDataVO, PassValueFromTypeEnum.REP_BODY);

                    return ImmutableList.of(curDataVO);
                }
            }
            return dataVOList;


        } else {

            //-----新增----
            //----body(obj)-下级Obj-下级item
            if(Boolean.TRUE.equals(caseDataVO.getIsItems())){
                long timestamp=System.currentTimeMillis();
                caseData=new StandardMockRespData();
                caseData.setParamSeq(timestamp);
                caseData.setParentKey(parentKey);
            }
            //-----新增-----
            if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REP_BODY);
                List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                    Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                    List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, null, nestedParameter1,
                            caseDataVO.getParamKey(), paramSeq2, parentKeyMap);
                    caseDataVOList.addAll(subCaseDataVO);
                }
                curDataVO.setChildren(caseDataVOList);
                return ImmutableList.of(curDataVO);
            }
            return ImmutableList.of(buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REP_BODY));
        }
    }

    /**
     * 特殊情况
     * @param sceneId
     * @param env
     * @param fromTypeEnum
     * @return
     */
    private CaseDataVO buildCaseDataFromApi(Long sceneId, String env,
                                                CaseDataVO caseDataVO, PassValueFromTypeEnum fromTypeEnum,String parentKey, Long time) {
        //time为父节点的时间
        if(parentKey==null){
            return MockRespDataUtils.setRespDataFromApi(sceneId, env,  caseDataVO, fromTypeEnum,parentKey,time);
        }
        String parentKey2 = time == null ? parentKey : parentKey + "_" + time;
        return MockRespDataUtils.setRespDataFromApi(sceneId, env,  caseDataVO, fromTypeEnum,parentKey2,time);
    }

    /**
     * @param caseId
     * @param env
     * @param caseData  caseDataVO的当面节点-或者在caseData表的当前节点
     * @param caseDataVO 当前节点定义
     * @param fromTypeEnum
     * @return
     */
    private CaseDataVO buildCaseDataV2(Long caseId, String env, Map<String, StandardMockRespData> paramKeyMap, StandardMockRespData caseData,
                                       CaseDataVO caseDataVO, PassValueFromTypeEnum fromTypeEnum) {
        StandardMockRespData caseData1 = caseData == null ? paramKeyMap.get(caseDataVO.getParamKey()) : caseData;
        return MockRespDataUtils.setRespDataV2(caseId, env, caseData1, caseDataVO, fromTypeEnum);
    }

    /**
     * 设置接口参数的值
     */
    public void setMockRespParamValue(SetMockParamValueReq req) {

        //查询一下该条记录的步骤Id,并得到所有的stepField 在caseData 中的记录
        if(StringUtils.isEmpty(req.getParamKey())||req.getSceneId()==null){
            return;
        }

        //清空该条数据
        if (req.getParamValue() == null && req.getValueDetail() == null && StringUtils.isBlank(req.getParentKey())) {
            this.deleteByCondition(req.getSceneId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
            return;
        }

        StandardMockRespData respData = this.getBySceneIdAndKey(req.getSceneId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
        if (respData == null) {
            if (req.getParamValue() != null || req.getValueDetail() != null) {
                //重新设置值，需要新增一条数据
                if (req.getValueDetail() != null) {
                    //设置为复合型
                    ValueDetailDTO valueDetailDTO = req.getValueDetail();
                    StandardMockRespData respData1 = new StandardMockRespData();
                    respData1.setSceneId(req.getSceneId());
                    respData1.setEnv(req.getEnv());
                    respData1.setValueType(ValueTypeEnum.COMPLEX.getCode());
                    respData1.setParamKey(req.getParamKey());
                    respData1.setParamValue(req.getParamValue());
                    respData1.setValueDetail(JSON.toJSONString(valueDetailDTO));
                    respData1.setParentKey(req.getParentKey());
                    respData1.setParamSeq(req.getParamSeq());
                    String entryParamType = entryInfoParamService.entryParamExist(req.getSceneId(), req.getParamKey());
                    respData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        respData1.setParamIn(entryParamType);
                    }
                    this.save(respData1);
                } else {
                    //设置为常值
                    StandardMockRespData respData1 = new StandardMockRespData();
                    respData1.setSceneId(req.getSceneId());
                    respData1.setEnv(req.getEnv());
                    respData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    respData1.setParamKey(req.getParamKey());
                    respData1.setParamValue(req.getParamValue());
                    respData1.setParamSeq(req.getParamSeq());
                    respData1.setParentKey(req.getParentKey());
                    String entryParamType = entryInfoParamService.entryParamExist(req.getSceneId(), req.getParamKey());
                    respData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        respData1.setParamIn(entryParamType);
                    }
                    this.save(respData1);
                }
            }
            return;
        }
        respData.setEnv(req.getEnv());
        respData.setParamValue(req.getParamValue());
        if (NULL_SYMBOL.equals(req.getParamValue())) {
            //特殊处理，参数设置为NULL
            respData.setValueType(ValueTypeEnum.CONSTANT.getCode());
            respData.setValueDetail("");
        }
        if (req.getValueDetail() == null) {
            //没有复合型参数值，说明为参数值为常量
            respData.setValueType(ValueTypeEnum.CONSTANT.getCode());
            respData.setValueDetail("");
        }
        if (req.getValueDetail() != null) {
            respData.setValueType(ValueTypeEnum.COMPLEX.getCode());
            ValueDetailDTO valueDetailDTO = req.getValueDetail();
            respData.setValueDetail(JSON.toJSONString(valueDetailDTO));
        }
        this.update(respData);
    }

    public void setMockRespParamValueV2(SetMockParamValueV2Req req) {
        if (CollectionUtils.isEmpty(req.getParam())) {
            return;
        }
        if(!ValueTypeEnum.CONSTANT.getCode().equals(req.getValueType())){
            throw new HTestAutoException("参数类型需要为常值!");
        }
        if (req.getParamValue() == null) {
            //清除数据
            req.getParam().forEach(param -> {
                StandardMockRespData targetData = this.getBySceneIdAndKey(req.getSceneId(), req.getEnv(), param.getParamKey(), param.getParentKey(), param.getParamSeq());
                if (StringUtils.isBlank(param.getParentKey())) {
                    if(targetData!=null){
                        standardMockRespDataMapper.deleteByPrimaryKey(targetData.getId());
                    }
                } else {
                    //说明数组中的，保留该条记录，清除paramValue
                    standardMockRespDataMapper.updateParamValueNull(targetData.getId());
                }

            });
        } else {
            req.getParam().forEach(param -> {
                StandardMockRespData caseData = this.getBySceneIdAndKey(req.getSceneId(), req.getEnv(), param.getParamKey(), param.getParentKey(), param.getParamSeq());
                if (caseData == null) {
                    if (req.getParamValue() != null) {
                        //重新设置值，需要新增一条数据。设置为常值
                        StandardMockRespData caseData1 = new StandardMockRespData();
                        caseData1.setSceneId(req.getSceneId());
                        caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                        caseData1.setParamKey(param.getParamKey());
                        caseData1.setEnv(req.getEnv());
                        caseData1.setParamValue(req.getParamValue());
                        caseData1.setParentKey(param.getParentKey());
                        caseData1.setParamSeq(param.getParamSeq());
                        //String entryParamType = entryInfoParamService.entryParamExist(req.getSceneId(), param.getParamKey());
                        caseData1.setSource(CaseDataSourceEnum.API.getCode());
//                        if (StringUtils.isNotEmpty(entryParamType)) {
//                            caseData1.setParamIn(entryParamType);
//                        }
                        this.save(caseData1);
                    }
                } else {
                    //更新参数值为常量
                    caseData.setParamValue(req.getParamValue());
                    caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    caseData.setValueDetail("");
                    caseData.setParamSeq(param.getParamSeq());
                    caseData.setParentKey(param.getParentKey());
                    this.update(caseData);
                }
            });
        }


    }

    /**
     *
     * @param req 入参
     */
    public void setMockRespItemsValue(SetItemsReq req) {
        if (Objects.isNull(req) || CollectionUtils.isEmpty(req.getSetItemsValueReqs())) {
            throw new HTestAutoException("item参数不能为空");
        }
        //新增item
        if (OperateTypeEnum.ADD.getCode().equals(req.getOperateType())) {
            req.getSetItemsValueReqs().forEach(item -> {
                StandardMockRespData respData = new StandardMockRespData();
                BeanUtils.copyProperties(item, respData);
                respData.setCreatedBy(ParameterThreadLocal.getName());
                respData.setUpdatedBy(ParameterThreadLocal.getName());
                standardMockRespDataMapper.save(respData);
            });
        } else if (OperateTypeEnum.DELETE.getCode().equals(req.getOperateType())) {
            SetItemsValueReq itemsValueReq = req.getSetItemsValueReqs().get(0);
            Condition<StandardMockRespData> findcondition = commonCondition(itemsValueReq);
            long count = standardMockRespDataMapper.countByCondition(findcondition);
            if (count == 1) {
                throw new HTestAutoException("删除失败, 至少保留一个Items节点");
            }
            req.getSetItemsValueReqs().forEach(item -> {
                Condition<StandardMockRespData> condition = commonCondition(item);
                condition.and().andEqual(StandardMockRespData::getParamSeq, item.getParamSeq());
                standardMockRespDataMapper.delete(condition);
            });
        }
    }

    /**
     * 恢复参数值为默认值
     */
    public void recoverMockParamDefaultValue(SetMockParamDefaultReq req) {
        StandardMockRespData caseData = this.getBySceneIdAndKey(req.getSceneId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
        Object defaultValue = req.getDefaultValue();
        if (defaultValue == null && StringUtils.isBlank(req.getParentKey())) {
            //删除该条数据
            this.deleteByCondition(req.getSceneId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
            List<SetMockParamDefaultReq> children = req.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                for (SetMockParamDefaultReq child : children) {
                    recoverMockParamDefaultValue(child);
                }
            }
        } else if (defaultValue == null && StringUtils.isNotBlank(req.getParentKey())) {
            //说明为数组中的，清除paramValue字段
            standardMockRespDataMapper.updateParamValueNull(caseData.getId());
            if (CollectionUtils.isNotEmpty(req.getChildren())) {
                for (SetMockParamDefaultReq child : req.getChildren()) {
                    recoverMockParamDefaultValue(child);
                }
            }
        } else {
            if (caseData == null) {
                //新增一条记录
                StandardMockRespData caseData1 = new StandardMockRespData();
                caseData1.setSceneId(req.getSceneId());
                caseData1.setParamKey(req.getParamKey());
                caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData1.setParamValue(String.valueOf(defaultValue));
                caseData1.setEnv(req.getEnv());
                caseData1.setParentKey(req.getParentKey());
                caseData1.setParamSeq(req.getParamSeq());
                this.save(caseData1);
            } else {
                //更新
                caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData.setParamValue(String.valueOf(defaultValue));
                caseData.setValueDetail("");
                this.update(caseData);
            }
            List<SetMockParamDefaultReq> children = req.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                for (SetMockParamDefaultReq child : children) {
                    recoverMockParamDefaultValue(child);
                }
            }
        }
    }

    /**
     * 公共查询
     *
     * @param req 查询内容
     * @return condition
     */
    public Condition<StandardMockRespData> commonCondition(SetItemsValueReq req) {
        Condition<StandardMockRespData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(StandardMockRespData::getSceneId, req.getSceneId());
        condition.and().andEqual(StandardMockRespData::getEnv, req.getEnv());
        condition.and().andEqual(StandardMockRespData::getParamKey, req.getParamKey());
        return condition;
    }

    public void deleteAllbySceneId(Long sceneId) {
        if(sceneId == null){
            return;
        }
        Condition<StandardMockRespData> condition = new Condition<>(StandardMockRespData.class);
        condition.and().andEqual(StandardMockRespData::getSceneId, sceneId);
        standardMockRespDataMapper.delete(condition);
    }
    public void deleteByCondition(Long sceneId, String env, String paramKey, String parentKey, Long paramSeq) {
        standardMockRespDataMapper.delete(getCommonCondition(sceneId, env, paramKey, parentKey, paramSeq));
    }

    private Condition<StandardMockRespData> getCommonCondition(Long sceneId, String env, String paramKey, String parentKey, Long paramSeq) {
        Condition<StandardMockRespData> condition = new Condition<>(StandardMockRespData.class);
        condition.and().andEqual(StandardMockRespData::getSceneId, sceneId);
        condition.and().andEqual(StandardMockRespData::getEnv, env);
        condition.and().andEqual(StandardMockRespData::getParamKey, paramKey);
        if (parentKey != null) {
            condition.and().andEqual(StandardMockRespData::getParentKey, parentKey);
        }
        if (paramSeq != null) {
            condition.and().andEqual(StandardMockRespData::getParamSeq, paramSeq);
        }
        return condition;
    }
    /**
     * 根据用例ID和环境，查询指定参数的值
     *
     * @param sceneId   用例ID
     * @param env      环境
     * @param paramKey 参数key
     */
    public StandardMockRespData getBySceneIdAndKey(Long sceneId, String env, String paramKey, String parentKey, Long paramSeq) {
        return standardMockRespDataMapper.findOne(getCommonCondition(sceneId, env, paramKey, parentKey, paramSeq));
    }

    /**
     * 新增数据
     */
    public Long save(StandardMockRespData mockRespData) {
        mockRespData.setCreatedBy(ParameterThreadLocal.getName());
        mockRespData.setUpdatedBy(ParameterThreadLocal.getName());
        mockRespData.setCreatedAt(null);
        mockRespData.setUpdatedAt(null);
        standardMockRespDataMapper.save(mockRespData);
        return mockRespData.getId();
    }

    public void update(StandardMockRespData mockRespData) {
        mockRespData.setUpdatedBy(ParameterThreadLocal.getName());
        mockRespData.setUpdatedAt(null);
        standardMockRespDataMapper.updateByPrimaryKey(mockRespData);
    }

    public List<StandardMockRespData> getBySceneId(Long sceneId, String env) {
        Condition<StandardMockRespData> condition = new Condition<>(StandardMockRespData.class);
        condition.and().andEqual(StandardMockRespData::getSceneId, sceneId);
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(StandardMockRespData::getEnv, env);
        }
        return standardMockRespDataMapper.findAllByCondition(condition);
    }

    /**
     * 初始化MockRespData数据
     * @param standardMockScene
     */
    public void initMockRespData(StandardMockScene standardMockScene) {
        ApiDefinition apiDefinition = testEntityService.saveFromApiCenter(TestEntityTypeEnum.API.getCode(),standardMockScene.getEntityId(), standardMockScene.getEntityVersion());
        this.initApiDataV2(standardMockScene.getId(), EnvEnum.SIT.name(), standardMockScene.getEntityId(), standardMockScene.getEntityVersion(),apiDefinition);
    }

    public void initApiDataV2(Long sceneId, String env, String apiId, String apiVersion, ApiDefinition apiDefinition) {
        if (StringUtils.isEmpty(apiId) || StringUtils.isEmpty(apiVersion) || Objects.isNull(apiDefinition)) {
            return;
        }
        //获取当前时间戳
        Calendar calendar = Calendar.getInstance();
        long timestamp = calendar.getTimeInMillis();
        ApiResp apiResp = apiDefinition.getResponse().get(0);
        List<CaseDataVO> children = apiResp.getChildren();

        List<CaseDataVO> cookieDataList = children.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cookieDataList)) {
            this.saveDefaultApiDataV2(sceneId, env, cookieDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> headDataList = children.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(headDataList)) {
            this.saveDefaultApiDataV2(sceneId, env, headDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> pathDataList = children.stream().filter(caseDataVO -> "path".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(pathDataList)) {
            this.saveDefaultApiDataV2(sceneId, env, pathDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> queryDataList = children.stream().filter(caseDataVO -> "query".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(queryDataList)) {
            this.saveDefaultApiDataV2(sceneId, env, queryDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> bodyDataList = children.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());
        //保存resqBody
        if (CollectionUtils.isNotEmpty(bodyDataList) && CollectionUtils.isNotEmpty(bodyDataList.get(0).getChildren())) {
            this.saveDefaultReqBodyParamV2(sceneId, env, bodyDataList.get(0).getChildren(), timestamp,
                    null, false);
        }
    }
    private void saveDefaultReqBodyParamV2(Long sceneId, String env, List<CaseDataVO> caseDataVOList, Long timestamp,
                                           String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isNotEmpty(caseDataVOList)) {
            for (CaseDataVO caseDataVO : caseDataVOList) {
                if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && CollectionUtils.isEmpty(caseDataVO.getChildren())) {
                    //array中基本类型，例如：int、string。则只保存item自己的一条
                    StandardMockRespData itemData = buildDefaultApiCaseDataV2(sceneId, env, caseDataVO, timestamp, parentKey);
                    this.save(itemData);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    initArrayParamV2(sceneId, env, caseDataVO, timestamp, parentKey, true);
                } else {
                    saveDefaultReqBodyParamV2(sceneId, env, caseDataVO.getChildren(), timestamp, caseDataVO.getParamKey(), caseDataVO.getIsItems());
                }
            }
        }
        saveDefaultApiDataV2(sceneId, env, caseDataVOList, timestamp, parentKey, isParentItems);
    }

    private void initArrayParamV2(Long caseId, String env, CaseDataVO caseDataVO, Long timestamp,
                                  String parentKey, boolean flag) {
        if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
            for (CaseDataVO child : caseDataVO.getChildren()) {
                initArrayParamV2(caseId, env, child, timestamp, caseDataVO.getParamKey(), false);
            }
        }
        String parentKey2 = flag ? parentKey : parentKey + "_" + timestamp;
        StandardMockRespData caseData = buildDefaultApiCaseDataV2(caseId, env, caseDataVO, timestamp, parentKey2);
        this.save(caseData);
    }

    private void saveDefaultApiDataV2(Long sceneId, String env, List<CaseDataVO> caseDataVOList, Long timestamp,
                                      String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isEmpty(caseDataVOList)) {
            return;
        }
        caseDataVOList.forEach(caseDataVO -> {
            if (caseDataVO.getDefaultValue() != null || isParentItems) {
                StandardMockRespData caseData = buildDefaultApiCaseDataV2(sceneId, env, caseDataVO, timestamp, parentKey);
                if (Boolean.FALSE.equals(isParentItems)) {
                    caseData.setParentKey(null);
                    caseData.setParamSeq(null);
                }
                standardMockRespDataMapper.save(caseData);
            }
        });
    }
    private StandardMockRespData buildDefaultApiCaseDataV2(Long sceneId, String env, CaseDataVO caseDataVO, Long timestamp,
                                               String parentKey) {
        String paramValue = caseDataVO.getDefaultValue() == null ? null : String.valueOf(caseDataVO.getDefaultValue());
        return buildDefaultApiCaseData(sceneId, env, caseDataVO.getParamKey(), timestamp, parentKey, paramValue);
    }

    private StandardMockRespData buildDefaultApiCaseData(Long sceneId, String env, String paramKey, Long timestamp,
                                             String parentKey, String paramValue) {
        return StandardMockRespData.builder()
                .sceneId(sceneId)
                .env(env)
                .source(CaseDataSourceEnum.API.getCode())
                .valueType(ValueTypeEnum.CONSTANT.getCode())
                .paramKey(paramKey)
                .parentKey(parentKey)
                .paramValue(paramValue)
                .paramSeq(timestamp)
                .createdBy(ParameterThreadLocal.getName())
                .updatedBy(ParameterThreadLocal.getName())
                .build();
    }

}
