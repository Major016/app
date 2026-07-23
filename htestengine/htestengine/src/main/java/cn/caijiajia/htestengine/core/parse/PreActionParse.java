package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.dto.CaseActionHandleResult;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.dto.redis.CaseActionBasicParam;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.ACTION_REDIS_KEY_FORMAT;
import static cn.caijiajia.htestengine.constant.RunConstant.ACTION_REDIS_KEY_FORMAT_2;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class PreActionParse extends AbstractParamParse implements InitializingBean {

    /** 参数来源为输入参数 */
    private static final String FROM_INPUT_SOURCE = "1";

    /** 参数来源为输出参数 */
    private static final String FROM_OUTPUT_SOURCE = "2";

    @Resource
    private RedisUtils redisUtils;

    /** 解析前置动作的输出参数值，默认取第一条数据
     * 规则：redisKey格式：{caseId}_{actionId}_{threadId}
     * redis中数据格式
     * @see CaseActionHandleResult
     * */
    public String doParse1(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        String actionKey = valueDetailResultDTO.getId();
        //redis中获取指定前置动作的执行结果，默认取第一条
        String redisKey = String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId, actionKey);
        String value = redisUtils.getKeyValue(redisKey);
        CaseActionHandleResult preActionResult = JSON.parseObject(value, CaseActionHandleResult.class);
        //获取指定输出参数的实际值
        String targetParamName = valueDetailResultDTO.getFromName();
        String source = valueDetailResultDTO.getSource();
        List<CaseActionBasicParam> inputParamList = preActionResult.getInputParam();
        List<CaseActionBasicParam> outputParamList = preActionResult.getOutputParam();
        if (FROM_OUTPUT_SOURCE.equals(source)) {
            if (CollectionUtils.isNotEmpty(outputParamList)) {
                List<CaseActionBasicParam> filterList = outputParamList.stream()
                        .filter(caseActionBasicParam -> targetParamName.equals(caseActionBasicParam.getParamName()))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(filterList)) {
                    return filterList.get(0).getActualValue();
                }
            }
        } else {
            if (CollectionUtils.isNotEmpty(inputParamList)) {
                List<CaseActionBasicParam> filterList = inputParamList.stream()
                        .filter(caseActionBasicParam -> targetParamName.equals(caseActionBasicParam.getParamName()))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(filterList)) {
                    return filterList.get(0).getActualValue();
                }
            }
        }
        log.error("前置动作: {}, 未找到目标参数: {}, 该前置动作的缓存结果: {}", valueDetailResultDTO.getId(), targetParamName, value);
        throw new HTestEngineException(String.format("未在前置动作,找到目标参数:%s", targetParamName));
    }
    @Override
    public String doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        String actionKey = valueDetailResultDTO.getId();
        //redis中获取指定前置动作的执行结果，默认取第一条
        String paramName=valueDetailResultDTO.getFromName();
        //
        String paramType=valueDetailResultDTO.getSource();
        String redisKey = String.format(ACTION_REDIS_KEY_FORMAT_2, flowCaseId, actionKey,paramType,paramName);
        String value = redisUtils.getKeyValue(redisKey);
        if(StringUtils.isNotBlank(value)){
            return value;
        }

        log.error("前置动作: {}, 未找到目标参数: {}", valueDetailResultDTO,redisKey);
        //throw new HTestEngineException(String.format("未在前置动作,找到目标参数:%s",redisKey));
        throw new HTestEngineException(String.format("未在前置动作,找到目标参数:%s",paramName));
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.PRE_ACTION.getCode(), this);
    }
}
