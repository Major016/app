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
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.REQ_PARAM_REDIS_KEY_FORMAT;

/**
 * @Author hanmei
 * @Date 2024/11/12 15:29
 * @Description 模板参数解析器
 *
 **/

@Component
@Slf4j
public class TempParamParse extends AbstractParamParse implements InitializingBean {

    @Resource
    private RedisUtils redisUtils;

    /**
     * 用例编辑阶段之后引用模板参数，直接从redis中获取
     * @param flowCaseId 流程用例ID
     * @param caseId     用例ID
     * 若为单用例，则flowCaseId = caseId；若为子用例，则flowCaseId=流程用例ID，caseId=子用例ID
     * @param detailResultDTO
     * @return
     */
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
            log.error("模板参数解析,未找到目标模板参数stepFieldId={}", paramKey);
            throw new HTestEngineException("模板参数解析,未找到目标模板参数stepFieldId:" + paramKey);
        }
        return targetReqParam.get(0).getActualValue();
    }

    /**
     * 考虑到模板参数引用模板参数，所以此处需要做特殊处理
     * 在用例编辑阶段就通过复合类型引用了模板参数，那么此时模板参数还未解析完无法从redis中获取，
     * 就需要从已解析的部分参数apiCaseRespActualParamList中取，或为解析的case_data数据 caseDataDO
     * @param flowCaseId
     * @param caseId
     * @param detailResultDTO
     * @param apiCaseRespActualParamList
     * @param caseDataDO
     * @return
     */
    @Override
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO detailResultDTO, List<ApiCaseRespActualParam> apiCaseRespActualParamList, List<CaseDataDO> caseDataDO){
        String paramKey = detailResultDTO.getId();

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
            log.error("模板参数解析,未找到目标模板参数stepFieldId={}", paramKey);
            throw new HTestEngineException("模板参数解析,未找到目标模板参数stepFieldId:" + paramKey);
        }
        return targetReqParamAfter.get(0).getActualValue();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.TEMP_PARAM.getCode(), this);
    }
}
