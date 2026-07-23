package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.api.def.ApiResp;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.domain.CaseInfoDO;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ApiResponseWithRunInfo;
import cn.caijiajia.htestengine.service.CaseInfoService;
import cn.caijiajia.htestengine.service.EntryInfoParamService;
import cn.caijiajia.htestengine.utils.ApiParamUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/3/20
 * 接口响应解析处理，处理响应参数中的传值
 */
@Component
@Slf4j
public class ParseRespHandle extends AbstractHandle<ApiResponseWithRunInfo, String> implements InitializingBean {

    @Resource
    private EntryInfoParamService entryInfoParamService;

    @Resource
    private CaseInfoService caseInfoService;

    @Override
    protected String doHandle(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO) throws Exception {
        formatApiRespParam(metaDTO);
        return null;
    }

    /** 将接口的respText保存到redis中，以便后续直接使用
     * 同时格式化接口实际resp，即将实际resp根据参数key，格式化为平行结构
     * */
    private void formatApiRespParam(ApiResponseWithRunInfo metaDTO) {
        Long caseId = metaDTO.getCaseId();
        CaseInfoDO caseInfoDO = caseInfoService.getById(caseId);

        List<ApiCaseRespActualParam> respActualParamList = new ArrayList<>();

        //请求入口中定义的resp_head对应的实际值，也保存到respActualParamList中
        List<EntryParamVO> entryRespHeadParams = entryInfoParamService.getRespHeaderParams(caseInfoDO.getEntryId());
        if (CollectionUtils.isNotEmpty(entryRespHeadParams)) {
            Map<String, String> responseHeaders = metaDTO.getResponseHeaders();
            for (EntryParamVO entryRespHeadParam : entryRespHeadParams) {
                String paramKey = entryRespHeadParam.getParamKey();
                String paramName = entryRespHeadParam.getName();
                String actualValue = responseHeaders.get(paramName);
                ApiCaseRespActualParam respHeadActualParam = ApiCaseRespActualParam.builder()
                        .caseId(caseId)
                        .env(metaDTO.getEnv())
                        .paramKey(paramKey)
                        .paramName(paramName)
                        .actualValue(actualValue)
                        .build();
                respActualParamList.add(respHeadActualParam);
            }
        }

        //存入httpCode
        if (!Objects.isNull(metaDTO.getHttpCode())) {
            ApiCaseRespActualParam respHeadActualParam = ApiCaseRespActualParam.builder()
                    .caseId(caseId)
                    .env(metaDTO.getEnv())
                    .paramKey("httpCode")
                    .paramName("httpCode")
                    .actualValue(metaDTO.getHttpCode())
                    .build();
            respActualParamList.add(respHeadActualParam);
        }

        if (StringUtils.isNotEmpty(metaDTO.getRespText())) {
            //接口实际resp和接口定义，映射为需要的数据格式，保存到缓存中
            ApiDefinition apiDefinition = metaDTO.getApiDefinition();
            List<ApiResp> responseList = apiDefinition.getResponse();
            ApiResp response1 = responseList.get(0);
            respActualParamList.addAll(ApiParamUtils.buildApiRespV2_fanxing(metaDTO.getCaseId(), metaDTO.getEnv(),
                    metaDTO.getRespText(), response1));
        }

        if (CollectionUtils.isNotEmpty(respActualParamList)) {
            String respActualParamStr = JSON.toJSONString(respActualParamList, SerializerFeature.DisableCircularReferenceDetect);
            log.info("接口实际resp和接口定义映射,caseId={},runLogId={},actualKeyValues={}", metaDTO.getCaseId(),
                    metaDTO.getRunLogId(), respActualParamStr);
            redisUtils.setCaseParamValue(String.format(API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId), respActualParamStr);
        }

    }

    @Override
    protected void saveResult(ApiResponseWithRunInfo responseWithRunInfo) {
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(responseWithRunInfo.getRunLogId());
        runStep.setType(RunStepEnum.PARSE_RESP.getCode());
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
        log.info("保存解析接口响应步骤信息, caseId={}, runLogId={}", responseWithRunInfo.getCaseId(), responseWithRunInfo.getRunLogId());
        caseRunStepService.save(runStep);

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.PARSE_RESP, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.PARSE_RESP.getCode();
    }
}
