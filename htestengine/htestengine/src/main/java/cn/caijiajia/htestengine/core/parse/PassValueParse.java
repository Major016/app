package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class PassValueParse extends AbstractParamParse implements InitializingBean {

    @Resource
    private RedisUtils redisUtils;

    /** 解析用例传值
     * */
    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO) {
        String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, flowCaseId, valueDetailResultDTO.getName());
        if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
            return redisUtils.getKeyValue(redisKey);
        }
        log.error("没有找到传值计算结果,传值名={}", valueDetailResultDTO.getName());
        throw new HTestEngineException("计算传值出错，传值名: " + valueDetailResultDTO.getName());
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.CASE_TV.getCode(), this);
    }
}
