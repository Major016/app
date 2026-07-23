package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.dto.ApiCaseInputActualParam;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.JavaBeanUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.REQ_PARAM_REDIS_KEY_FORMAT;

/**
 * @author chenxiao
 * @date 2024/1/30
 * 请求参数解析器
 */
@Component
@Slf4j
public class ReqParamParse extends AbstractParamParse implements InitializingBean {
    @Resource
    private RedisUtils redisUtils;

    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO detailResultDTO) {
        String paramKey = detailResultDTO.getId();
        String reqParams = redisUtils.getKeyValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseInputActualParam> inputActualParamList = JSON.parseArray(reqParams, ApiCaseInputActualParam.class);
        List<ApiCaseInputActualParam> targetReqParam = inputActualParamList
                .stream()
                .filter(item -> {
                    String key = item.getParamSeq() == null ? item.getParamKey() : item.getParamKey() + "_" + item.getParamSeq();
                    return paramKey.equals(key);
                }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(targetReqParam)) {
            log.error("请求参数解析,未找到目标请求参数key={}", paramKey);
            throw new HTestEngineException("请求参数解析,未找到目标请求参数key:" + paramKey);
        }
        return targetReqParam.get(0).getActualValue();
    }

    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO detailResultDTO, List<ApiCaseRespActualParam> apiCaseRespActualParamList,List<CaseDataDO> caseDataDO){
        String paramKey = detailResultDTO.getId();
//        String reqParams = redisUtils.getKeyValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId));

        List<ApiCaseInputActualParam> inputActualParamList = JavaBeanUtils.copyBeans(apiCaseRespActualParamList, ApiCaseInputActualParam.class);

        List<ApiCaseInputActualParam> targetReqParam = inputActualParamList
                .stream()
                .filter(item -> {
                    String key = item.getParamSeq() == null ? item.getParamKey() : item.getParamKey() + "_" + item.getParamSeq();
                    return paramKey.equals(key);
                }).collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(targetReqParam)){
            return targetReqParam.get(0).getActualValue();
        }

        //请求参数引用请求参数的情况下，避免引用的的请求参数【要为常值】，排在此参数之下，
        List<ApiCaseInputActualParam> targetReqParamAfter = caseDataDO
                .stream()
                .filter(item -> {
                    String key = item.getParamSeq() == null ? item.getParamKey() : item.getParamKey() + "_" + item.getParamSeq();
                    return paramKey.equals(key);
                })
                .map(item->{
                    return ApiCaseInputActualParam.builder()
                            .caseId(item.getCaseId())
                            .paramKey(item.getParamKey())
                            .paramSeq(item.getParamSeq())
                            .env(item.getEnv())
                            .actualValue(item.getParamValue())
                            .build();
                }).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(targetReqParamAfter)) {
            log.error("请求参数解析,未找到目标请求参数key={}", paramKey);
            throw new HTestEngineException("请求参数解析,未找到目标请求参数key:" + paramKey);
        }
        return targetReqParamAfter.get(0).getActualValue();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.REQ_PARAM.getCode(), this);
    }
}
