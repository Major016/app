package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.common.vo.ExecuteDbVO;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.comp.SqlExecuteProxy;
import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.domain.ConfDatasource;
import cn.caijiajia.htestengine.domain.ConfDatasourceConnect;
import cn.caijiajia.htestengine.dto.ApiCaseInputActualParam;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ColumnInfoDTO;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.ConfDatasourceConnectService;
import cn.caijiajia.htestengine.service.ConfDatasourceService;
import cn.caijiajia.htestengine.utils.EncryptUtils;
import cn.caijiajia.htestengine.utils.JavaBeanUtils;
import cn.caijiajia.htestengine.utils.JdbcUtils;
import cn.caijiajia.htestengine.utils.SqlParseUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/4/3
 * 数据源参数解析器，执行自定义的SQL脚本
 */
@Component
@Slf4j
public class DatasourceParse extends AbstractParamParse implements InitializingBean {

    @Resource
    private ConfDatasourceConnectService confDatasourceConnectService;

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    private SqlExecuteProxy sqlExecuteProxy;

    @Value("${app.env}")
    private String appEnv;

    @Resource
    private RedisUtils redisUtils;


    /**
     * 执行不到
     * @param flowCaseId 流程用例ID
     * @param caseId     用例ID
     * 若为单用例，则flowCaseId = caseId；若为子用例，则flowCaseId=流程用例ID，caseId=子用例ID
     * @param valueDetailResultDTO
     * @return
     */
    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        if (StringUtils.isBlank(valueDetailResultDTO.getId())) {
            throw new CjjClientException(1001,"参数解析器-数据源SQL解析：数据源ID不能为空");
        }
        if (StringUtils.isBlank(valueDetailResultDTO.getEnv())) {
            throw new CjjClientException(1002,"参数解析器-数据源SQL解析：Env不能为空");
        }
        return doParse(flowCaseId,caseId,valueDetailResultDTO,null,null);
    }


    /**
     * 编译用例时调用，需要传入apiCaseRespActualParamList
     * @param flowCaseId 流程用例Id
     * @param caseId 执行的用例Id
     * @param valueDetailResultDTO  复合型时，具体json数据
     * @param apiCaseRepActualParamList  解析后case_data表数据：为了替换REQ的参数
     * @param caseDataDO  为解析的case_data表数据：为了替换REQ的参数
     * @return
     */
    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO, List<ApiCaseRespActualParam> apiCaseRepActualParamList, List<CaseDataDO> caseDataDO) {

        String datasourceId = valueDetailResultDTO.getId();
        ConfDatasource datasourceDO = confDatasourceService.getById(Long.parseLong(datasourceId));
        ConfDatasourceConnect connectInfo = confDatasourceConnectService.getConnectInfo(Long.parseLong(datasourceId), valueDetailResultDTO.getEnv());
        String actualPassword = EncryptUtils.aesDecrypt(connectInfo.getPassword());
        String sql=null;
        Map<String,String> paramMap=null;
        try {

//        String sql = valueDetailResultDTO.getName();

            if(CollectionUtils.isNotEmpty(valueDetailResultDTO.getChildren())){
                //获取sql
                List<Object> collect = valueDetailResultDTO.getChildren().stream()
                        .map(ValueDetailResultDTO::getActualValue)
                        .collect(Collectors.toList());
                sql=String.valueOf(collect.get(0));
                //
                List<Map<String, String>> collectParamMap = valueDetailResultDTO.getChildren().stream()
                        .map(ValueDetailResultDTO::getParamMap)
                        .collect(Collectors.toList());
                paramMap=collectParamMap.get(0);
            }

            if(StringUtils.isBlank(sql)){
                return null;
            }

            //1、请求参数组装

            //请求参数的实际值，包括req_header

            //解析后case_data表，的请求参数值
            Map<String, Object> paramKeyAndActualValueMap=new HashedMap();
            if(CollectionUtils.isNotEmpty(apiCaseRepActualParamList)){
                apiCaseRepActualParamList.stream()
                        .filter(param -> StringUtils.isNotBlank(param.getParamKey()))
//                        .collect(Collectors.toMap(ApiCaseRespActualParam::getParamKey, ApiCaseRespActualParam::getActualValue, (k1, k2) -> k2));
                        .forEach(param->paramKeyAndActualValueMap.put(param.getParamKey(), param.getActualValue()));
            }


            //解析前的case_data表，请求参数引用请求参数的情况下，避免引用的的请求参数【要为常值】，排在此参数之下，
            Map<String, Object> paramKeyAndValueMap=new HashedMap();
            if(CollectionUtils.isNotEmpty(caseDataDO)){
                caseDataDO.stream()
                        .filter(caseD -> StringUtils.isNotBlank(caseD.getParamKey()))
//                        .collect(Collectors.toMap(CaseDataDO::getParamKey, CaseDataDO::getParamValue, (k1, k2) -> k2));
                        .forEach(caseD->paramKeyAndValueMap.put(caseD.getParamKey(), caseD.getParamValue()));
            }

            //2、接口实际返回值和参数key的映射关系
            String respFormat = redisUtils.getKeyValue(String.format(API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
            List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respFormat, ApiCaseRespActualParam.class);
            Map<String, Object> respParamNameAndValue=null;
           /* if(CollectionUtils.isNotEmpty(respActualParamList)){
                for(ApiCaseRespActualParam param:respActualParamList){
                    respParamNameAndValue.put(param.getParamName(), param.getActualValue());
                }
            }*/

            if(CollectionUtils.isNotEmpty(respActualParamList)){
               respParamNameAndValue = respActualParamList.stream()
                       .filter(resp -> resp.getActualValue()!=null)
                       // public V merge(K key, V value,
                       //                   BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
                       //value 为空会报错
                       .collect(Collectors.toMap(ApiCaseRespActualParam::getParamName, ApiCaseRespActualParam::getActualValue, (k1, k2) -> k2));
            }

            //3、识别sql中的 ${REQ.XXX}、 ${RSP.XXX}、 ${GET.XXX}，然后分别从请求参数、应答参数、传值参数中获取对应参数值，并替换原sql中
            Set<String> params = SqlParseUtils.parseExecuteParam(sql);
            if(CollectionUtils.isNotEmpty(params)){
                for (String param:params) {
                    if(param.substring(0,4).equals("REQ.")){
                        //去请求参数中取，如果数据源是在请求参数中，那么需要在内存中匹配；如果数据源是在断言中，那么需要在redis中取
                        //截取属性
                        String paramReq = param.substring(4);
                        if(paramMap==null||paramMap.size()==0){
                            log.warn("参数解析器-数据源SQL执行,paramMap为空，无法解析"+param+"参数");
                            throw new HTestEngineException("SQL解析失败，无法解析'${"+param+"}'参数");
                        }
                        String key = paramMap.getOrDefault(paramReq, null);

                        if(StringUtils.isBlank(key)){
                            throw new Exception("SQL解析失败，无法解析'${"+param+"}'参数");
                        }
                        Object value =null;

                        //先取解析后的paramKeyAndActualValueMap值，取不到再取解析前的paramKeyAndValueMap值
                        if(paramKeyAndActualValueMap!=null&&paramKeyAndActualValueMap.size()!=0){
                            value = paramKeyAndActualValueMap.getOrDefault(key,null);
                        }

                        if(value==null){
                            if(paramKeyAndValueMap!=null&&paramKeyAndValueMap.size()!=0){
                                value = paramKeyAndValueMap.getOrDefault(key,null);
                            }
                        }
                        if(value!=null){
                            sql=sql.replaceAll("\\$\\{"+param+"\\}", String.valueOf(value));
                        }
                        if(value==null){
                            throw new HTestEngineException("SQL解析失败，无法解析'${"+param+"}'参数");
                        }

                    } else if (param.substring(0,4).equals("RSP.")) {
                        //截取属性
                        String paramResp = param.substring(4);

                        if(respParamNameAndValue!=null&&respParamNameAndValue.size()!=0){
                            Object value = respParamNameAndValue.get(paramResp);
                            //赋值
                            if(value!=null){
                                sql=sql.replaceAll("\\$\\{"+param+"\\}", String.valueOf(value));
                            }
                            if(value==null){
                                throw new HTestEngineException("SQL解析失败，无法解析'${"+param+"}'参数");
                            }
                        }else{
                            throw new HTestEngineException("SQL解析失败，无法解析'${"+param+"}'参数");
                        }

                    }else if(param.substring(0,4).equals("GET.")){

                        //截取属性
                        String paramGet = param.substring(4);

                        String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, flowCaseId, paramGet);
                        if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
                            //GET.后面的不能随便取名字
                            sql=sql.replaceAll("\\$\\{"+param+"\\}", redisUtils.getKeyValue(redisKey));
                        }else{
                            throw new HTestEngineException("SQL解析失败，无法解析'${"+param+"}'参数");
                        }
                    }
                }

            }
        }catch (Exception e) {
            log.error("数据源SQL解析出错,SQL:" + sql, e);
            String msg="数据源SQL解析出错,SQL:" + sql;
            if(StringUtils.isNotBlank(e.getMessage())){
                msg=e.getMessage();
            }
            throw new HTestEngineException(msg);
        }
        if(sql.contains("$")){
            throw new HTestEngineException("SQL解析失败，存在无法解析的参数，sql:"+sql);
        }

        List<ColumnInfoDTO> columnInfoDTOList = SqlParseUtils.parseColumnList(sql);
        List<String> columnNames = columnInfoDTOList.stream().map(ColumnInfoDTO::getColumnName).collect(Collectors.toList());
        //TODO SQL中引用其他变量，暂时不做，即不处理SQL，直接执行
        //调用jdbcUtils执行sql脚本
        JSONArray lastResult = new JSONArray();
        //执行sql，转发到sit 环境执行。判断环境，只有prod环境才需要转发到sit
        try{
            if ("prod".equals(appEnv)) {
                lastResult = sqlExecuteProxy.executeSqlToSit(ExecuteDbVO.builder()
                        .url(connectInfo.getUrl())
                        .username(connectInfo.getUsername())
                        .password(actualPassword)
                        .script(sql)
                        .dbName(datasourceDO.getName())
                        .fields(columnNames)
                        .build()
                );
            } else {

                lastResult = JdbcUtils.executeSQL(connectInfo.getUrl(), datasourceDO.getName(), connectInfo.getUsername(),
                            actualPassword, sql, columnNames);
            }

            log.info("参数解析器-数据源SQL执行,SQL: {}, result: {}", sql, lastResult);

            //如果不是select语句则lastResult=[],为空
            if (lastResult.isEmpty()) {
//                log.warn("参数解析器-数据源SQL执行,没有查询到数据");
//                throw new HTestEngineException("数据源SQL执行,没有查询到数据");
                return lastResult;
            }
        }catch (Exception e) {
            log.error("参数解析器-数据源SQL执行出错,SQL:" + sql, e);
            throw new HTestEngineException(e.getMessage());
        }

        //第一行
        JSONObject firstRow = lastResult.getJSONObject(0);
        if (columnNames.size() == 1) {
            String columnName = columnNames.get(0);
            return firstRow.getString(columnName);
        }
        return firstRow;
    }

    /**
     * 传值时，调用
     * @param flowCaseId 流程用例Id
     * @param caseId 执行的用例Id
     * @param env 环境
     * @param respText  响应--没用
     * @param valueDetailResultDTO
     * @return
     */
    @Override
    public Object doParse(Long flowCaseId, Long caseId, String env, String reqText, String respText, ValueDetailResultDTO valueDetailResultDTO,List<ApiCaseRespActualParam> actualParamList) {
        valueDetailResultDTO.setEnv(env);
        //传值调用时，用例编译已经把解析的实际值存入了redis中，所以最后俩个参数不需要了
        return doParse(flowCaseId,caseId,valueDetailResultDTO,actualParamList,null);
    }
    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.DB.getCode(), this);
    }

    public static void main(String[] args) {
        String sql="select  case_id from case_data where param_key='${REQ.userName}' or param_value='${REQ.password}' ";
        String param="REQ.userName";
        sql=sql.replaceAll("\\$\\{"+param+"\\}", "11111");
    }
}
