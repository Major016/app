package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.common.req.ProxySitApiReq;
import cn.caijiajia.htestengine.common.resp.CommonHttpResp;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenxiao
 * @date 2024/3/20
 * 发送请求
 */
@Component
@Slf4j
public class SendRequestHandle extends AbstractHandle<ApiRequestInfo, ApiResponseWithRunInfo> implements InitializingBean {

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.api.url}")
    private String proxyApiUrl;

    @Override
    protected ApiResponseWithRunInfo doHandle(Long flowCaseId, Long caseId, ApiRequestInfo apiRequestInfo) throws Exception {
        String host = apiRequestInfo.getHost();
        if (host.contains("prod.") || host.contains("prd.") || host.contains("pre.")) {
            throw new HTestEngineException("禁止调用pre或者prod环境接口");
        }
        Request request = apiRequestInfo.getRequest();
        HttpUrl httpUrl = request.url();
        log.info("调用api: {}", httpUrl.url());

        Integer responseCode = 200;
        Map<String, String> responseHead = new HashMap<>();
        String respText = "";
        String proxyApiExceptionMessage = null;
        if ("prod".equals(appEnv)) {
            //prod环境，接口调用转发到sit
            String path = apiRequestInfo.getPath();
            Map<String, String> reqHeader = apiRequestInfo.getHeader();
            Map<String, String> queryParam = apiRequestInfo.getQuery();
            String reqBody = apiRequestInfo.getReqBody();

            ProxySitApiReq req = new ProxySitApiReq();
            req.setHost(host);
            req.setMethod(apiRequestInfo.getMethod());
            req.setPath(path);
            req.setHeaders(reqHeader);
            req.setQueryParam(queryParam);
            req.setBody(reqBody);

            String proxyResp = HttpClientUtils.doPostJson(proxyApiUrl, null, null, JSON.toJSONString(req));
            CommonHttpResp commonHttpResp = JSON.parseObject(proxyResp, CommonHttpResp.class);
            responseCode = commonHttpResp.getHttpCode();
            respText = commonHttpResp.getRespText();
            responseHead = commonHttpResp.getResponseHeaders();
            proxyApiExceptionMessage = commonHttpResp.getExceptionMessage();

        } else {
            Response response = HttpClientUtils.basicRequest(request);
            Headers responseHeaders = response.headers();
            Set<String> headNames = responseHeaders.names();
            List<String> headNameList = new ArrayList<>(headNames);
            Map<String, String> responseHeaderMap = new HashMap<>(headNames.size());
            headNameList.forEach(headName -> responseHeaderMap.put(headName, responseHeaders.get(headName)));

            responseCode = response.code();
            responseHead = responseHeaderMap;
            if (response.body() != null) {
                respText = response.body().string();
                log.info("调用api: {}, httpCode: {}, resp: {}", httpUrl.url(), response.code(), respText);
            }
        }
        ApiResponseWithRunInfo result = new ApiResponseWithRunInfo();
        result.setResponseHeaders(responseHead);
        result.setHttpCode(responseCode);
        result.setRespText(respText);
        log.info("调用api-getReqBody: {},respText={}", apiRequestInfo.getReqBody(),respText);
        result.setRepText(apiRequestInfo.getReqBody());
        result.setCaseId(apiRequestInfo.getCaseId());
        result.setRunLogId(apiRequestInfo.getRunLogId());
        result.setEnv(apiRequestInfo.getEnv());
        this.setResult(result);
        //需要断言处理httpCode
       /* if (responseCode == null || responseCode != 200) {
            throw new HTestEngineException("接口响应状态码不是200,httpCode=" + responseCode);
        }*/
        if ("prod".equals(appEnv) && StringUtils.isNotEmpty(proxyApiExceptionMessage)) {
            throw new HTestEngineException("接口调用出错:" + proxyApiExceptionMessage);
        }
        return result;
    }

    @Override
    protected void saveResult(ApiRequestInfo apiRequestInfo) {
        //保存run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(apiRequestInfo.getRunLogId());
        runStep.setType(RunStepEnum.NETWORK.getCode());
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
        log.info("保存发送请求步骤信息, caseId={}, runLogId={}", apiRequestInfo.getCaseId(), apiRequestInfo.getRunLogId());
        caseRunStepService.save(runStep);

        //保存run_log_detail
        ApiResponseWithRunInfo apiResponseWithRunInfo = this.getResult();
        Map<String, Object> map = new LinkedHashMap<>();
        //保存response header
        map.put("httpStatus", apiResponseWithRunInfo.getHttpCode());
        map.put("header", apiResponseWithRunInfo.getResponseHeaders());
        map.put("body", apiResponseWithRunInfo.getRespText());
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setType(LogDetailTypeEnum.REP_BYTE.getCode());
        logDetail.setRunLogId(apiRequestInfo.getRunLogId());
        logDetail.setContent(JSON.toJSONString(map));
        log.info("保存接口响应, caseId={}, runLogId={}", apiRequestInfo.getCaseId(), apiRequestInfo.getRunLogId());
        runLogDetailService.saveContentToOss(logDetail);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.NETWORK, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.NETWORK.getCode();
    }
}
