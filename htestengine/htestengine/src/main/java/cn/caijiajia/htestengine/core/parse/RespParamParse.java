package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/4/3
 * 应答参数解析器
 */
@Component
@Slf4j
public class RespParamParse extends AbstractParamParse implements InitializingBean {

    @Resource
    private RedisUtils redisUtils;

    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        String paramKey = valueDetailResultDTO.getId();
        //接口实际返回值和参数key的映射关系
        String respFormat = redisUtils.getKeyValue(String.format(API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respFormat, ApiCaseRespActualParam.class);
        List<ApiCaseRespActualParam> targetRespParam = respActualParamList
                .stream()
                .filter(respActualParam -> respActualParam.getParamKey().equals(paramKey))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(targetRespParam)) {
            log.error("解析resp, 未找到目标参数key={}", paramKey);
            throw new HTestEngineException("未在应答参数中找到目标参数: " + paramKey);
        }
        return targetRespParam.get(0).getActualValue();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.REP_PARAM.getCode(), this);
    }
}
