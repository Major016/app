package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.constant.RunConstant;
import cn.caijiajia.htestengine.domain.ConfVariable;
import cn.caijiajia.htestengine.dto.ApiCaseInputActualParam;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.ConfVariableService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 断言会调用
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class VariableParse extends AbstractParamParse implements InitializingBean {

    /** 标记取当前参数，对应conf_variable中value */
    private static final String CURRENT_PARAM = "metaValue";
    private static final String CASE_ID = "caseId";
    private static final String FLOW_CASE_ID = "flowCaseId";
    private static final String CASE_ENV = "caseEnv";
    private static final String RESPONSE_Msg = "responseMsg";
    private static final String REQUEST_Msg = "requestMsg";

    @Resource
    private ConfVariableService confVariableService;

    @Resource
    private RedisUtils redisUtils;

    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        String name = valueDetailResultDTO.getName();
        String value = confVariableService.getValue(name);
        if (CURRENT_PARAM.equals(name)) {
            //标记为取当前参数值
            String targetParamKey = valueDetailResultDTO.getFromId();
            String fromType = valueDetailResultDTO.getExtra();//来源于请求参数还是应答参数
            Integer fromTypeInt = Integer.parseInt(fromType);
            if (PassValueFromTypeEnum.reqTypes().contains(fromTypeInt)) {
                //请求参数实际值中获取
                String inputParamActualValues = redisUtils.getKeyValue(String.format(RunConstant.REQ_PARAM_REDIS_KEY_FORMAT, caseId));
                List<ApiCaseInputActualParam> inputActualParamList = JSON.parseArray(inputParamActualValues, ApiCaseInputActualParam.class);
                List<ApiCaseInputActualParam> targetParamValueList = inputActualParamList.stream()
                        .filter(inputActualParam -> inputActualParam.getParamKey().equals(targetParamKey)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(targetParamValueList)) {
                    return targetParamValueList.get(0).getActualValue();
                } else {
                    log.warn("当前参数变量解析,未在请求参数实际值中找到目标参数,caseId={},paramKey={}", caseId, targetParamKey);
                    throw new HTestEngineException("未在请求参数实际值中找到目标参数,paramKey: " + targetParamKey);
                }
            }
            //接口resp实际值中获取
            String respActualValues = redisUtils.getKeyValue(String.format(RunConstant.API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
            List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respActualValues, ApiCaseRespActualParam.class);
            List<ApiCaseRespActualParam> targetParamList = respActualParamList.stream()
                    .filter(respActualParam -> respActualParam.getParamKey().equals(targetParamKey)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(targetParamList)) {
                return targetParamList.get(0).getActualValue();
            } else {
                log.warn("当前参数变量解析,未在resp参数实际值中找到目标参数,caseId={},paramKey={}", caseId, targetParamKey);
                throw new HTestEngineException("未在resp参数实际值中找到目标参数,paramKey: " + targetParamKey);
            }
        }

        if(CASE_ID.equals(name)){
            return caseId;
        }

        if(FLOW_CASE_ID.equals(name)){
            return flowCaseId;
        }

        if(CASE_ENV.equals(name)){
            return "SIT";
        }

        Long id = Long.parseLong(valueDetailResultDTO.getId());
        return confVariableService.getValue(id);
    }

    @Override
    public Object doParse(Long flowCaseId, Long caseId, String env, String reqText, String respText, ValueDetailResultDTO valueDetailResultDTO,List<ApiCaseRespActualParam> actualParamList) {
        String name = valueDetailResultDTO.getName();
        String value = confVariableService.getValue(name);
        if (CURRENT_PARAM.equals(name)) {
            //标记为取当前参数值
            String targetParamKey = valueDetailResultDTO.getFromId();
            String fromType = valueDetailResultDTO.getExtra();//来源于请求参数还是应答参数
            Integer fromTypeInt = Integer.parseInt(fromType);
            if (PassValueFromTypeEnum.reqTypes().contains(fromTypeInt)) {
                //请求参数实际值中获取
                String inputParamActualValues = redisUtils.getKeyValue(String.format(RunConstant.REQ_PARAM_REDIS_KEY_FORMAT, caseId));
                List<ApiCaseInputActualParam> inputActualParamList = JSON.parseArray(inputParamActualValues, ApiCaseInputActualParam.class);
                List<ApiCaseInputActualParam> targetParamValueList = inputActualParamList.stream()
                        .filter(inputActualParam -> inputActualParam.getParamKey().equals(targetParamKey)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(targetParamValueList)) {
                    return targetParamValueList.get(0).getActualValue();
                } else {
                    log.warn("当前参数变量解析,未在请求参数实际值中找到目标参数,caseId={},paramKey={}", caseId, targetParamKey);
                    throw new HTestEngineException("未在请求参数实际值中找到目标参数,paramKey: " + targetParamKey);
                }
            }
            //接口resp实际值中获取
            String respActualValues = redisUtils.getKeyValue(String.format(RunConstant.API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
            List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respActualValues, ApiCaseRespActualParam.class);
            List<ApiCaseRespActualParam> targetParamList = respActualParamList.stream()
                    .filter(respActualParam -> respActualParam.getParamKey().equals(targetParamKey)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(targetParamList)) {
                return targetParamList.get(0).getActualValue();
            } else {
                log.warn("当前参数变量解析,未在resp参数实际值中找到目标参数,caseId={},paramKey={}", caseId, targetParamKey);
                throw new HTestEngineException("未在resp参数实际值中找到目标参数,paramKey: " + targetParamKey);
            }
        }

        if(CASE_ID.equals(name)){
            return caseId;
        }

        if(FLOW_CASE_ID.equals(name)){
            return flowCaseId;
        }

        if(CASE_ENV.equals(name)){
            return env;
        }

        if(RESPONSE_Msg.equals(name)){
            return respText;
        }

        if (REQUEST_Msg.equals(name)) {
            return reqText;
        }


        Long id = Long.parseLong(valueDetailResultDTO.getId());
        return confVariableService.getValue(id);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.VAR.getCode(), this);
    }
}
