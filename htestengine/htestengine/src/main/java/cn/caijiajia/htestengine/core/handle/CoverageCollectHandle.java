package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.common.req.ProxySitApiReq;
import cn.caijiajia.htestengine.common.resp.CommonHttpResp;
import cn.caijiajia.htestengine.common.resp.CommonResp;
import cn.caijiajia.htestengine.common.vo.GenerateCoverageParam;
import cn.caijiajia.htestengine.common.vo.HtestdemoConfigVO;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.domain.AiGenerateFuzzingReqDO;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.dto.execute.ExecuteLastMetaDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.AiGenerateFuzzingReqService;
import cn.caijiajia.htestengine.utils.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;

/**
 * @author chenjicheng
 * @date 2025/02/14
 * 收集覆盖率
 */
@Component
@Slf4j
public class CoverageCollectHandle extends AbstractHandle<ExecuteLastMetaDTO, CoverageCollectHandleResult> implements InitializingBean {

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.api.url}")
    private String proxyApiUrl;

    @Value("${htestdemo.host}")
    private String host;

    @Autowired
    private HTestDemoUtils hTestDemoUtils;

    @Autowired
    private Configs configs;
    @Autowired
    private AiGenerateFuzzingReqService aiGenerateFuzzingReqService;

    @Override
    protected CoverageCollectHandleResult doHandle(Long flowCaseId, Long caseId, ExecuteLastMetaDTO paramDTO) throws Exception {
        // 1、每个用例都去触发一下覆盖率生成,
        // 2、获取用例的覆盖率数据，并保存到mysql中
        // 3、判断是否是最后一个， 是则继续循环触发覆盖率生成
        // 4、现在是需要调用两个接口，一个触发生成，一个获取数据，后期可以集成到一个agent流程中

        if (!Objects.equals(paramDTO.getGenerateId(), paramDTO.getCaseId())) {
            return null;
        }

        log.info("开始触发覆盖率生成{}", JSON.toJSONString(paramDTO));

        Map<String,Object > configMap = configs.getCoverageConfigMap();
        if(configMap==null||configMap.isEmpty()){
            throw new HTestEngineException("未配置 htestdemo_coverage_config");
        }

        //调用覆盖率合并接口
        String lastFuzzingId = aiGenerateFuzzingReqService.getLastFuzzingId(paramDTO);

        if(StringUtils.isNotEmpty(lastFuzzingId) && !StringUtils.equals(lastFuzzingId,"-1")){
            mergeCoverage(configMap,paramDTO,lastFuzzingId);
        }

        //获取覆盖率
        Object obtainCoverageObj = configMap.getOrDefault("obtain_coverage_api",null);
        if(obtainCoverageObj==null){
            throw new HTestEngineException("未配置 obtain_coverage_api");
        }
        HtestdemoConfigVO obtainCoverageApi = JSON.parseObject(JSON.toJSONString(obtainCoverageObj), HtestdemoConfigVO.class);

        Map<String, String> header = new HashMap<>();
        Map<String, String> queryParam = new HashMap<>();
        header.put("Content-Type", "application/json;charset=utf-8");

        Map<String, String> bodyParam = new HashMap<>();

        //GenerateCoverageParam generateCoverageParam = configs.getGenerateCoverageParam();
        Object coverageParamObj = configMap.getOrDefault("generate_coverage_param", null);
        if (coverageParamObj == null) {
            throw new HTestEngineException("未配置 generate_coverage_param");
        }
        GenerateCoverageParam generateCoverageParam = JSON.parseObject(JSON.toJSONString(coverageParamObj), GenerateCoverageParam.class);

        bodyParam.put("caseId", paramDTO.getFuzzingId());
        bodyParam.put("execFilePath", generateCoverageParam.getExecFilePath());
        bodyParam.put("classFilesPath", generateCoverageParam.getClassFilesPath());
        bodyParam.put("sourceFilesPath", generateCoverageParam.getSourceFilesPath());
        Integer responseCode = 200;
        String respText = "";
        String proxyApiExceptionMessage = null;
        //调用 htestdemo/obtain/coverage 获取覆盖率数据
        if ("prod".equals(appEnv)) {

            ProxySitApiReq req = new ProxySitApiReq();
            req.setHost(host);
            req.setPath(obtainCoverageApi.getPath());
            req.setQueryParam(queryParam);
            req.setMethod(obtainCoverageApi.getMethod());
            req.setHeaders(header);
            req.setBody(JSON.toJSONString(bodyParam));
            String proxyResp = HttpClientUtils.doPostJson(proxyApiUrl, null, null, JSON.toJSONString(req));
            CommonHttpResp commonHttpResp = JSON.parseObject(proxyResp, CommonHttpResp.class);
            responseCode = commonHttpResp.getHttpCode();
            respText = commonHttpResp.getRespText();
            proxyApiExceptionMessage = commonHttpResp.getExceptionMessage();
        } else {
            log.info("sit环境, 开始调用htestdemo平台获取覆盖率接口, url: {}",host+obtainCoverageApi.getPath());
            Response response = HttpClientUtils.request(host, obtainCoverageApi.getPath()
                    , obtainCoverageApi.getMethod(), header, queryParam,  JSON.toJSONString(bodyParam));
            responseCode = response.code();
            respText = response.body().string();
            log.info("获取覆盖率接口调用结果: {}", respText);
        }

        if ("prod".equals(appEnv) && StringUtils.isNotEmpty(proxyApiExceptionMessage)) {
            throw new HTestEngineException("获取覆盖率接口调用出错:" + proxyApiExceptionMessage);
        }
        if (responseCode == null || responseCode != 200) {
            log.warn("获取覆盖率接口调用出错接口调用出错:" + host+obtainCoverageApi.getPath());
            throw new HTestEngineException("获取覆盖率接口调用出错:" + host+obtainCoverageApi.getPath());
        }

        CommonResp commonResp = JSON.parseObject(respText, CommonResp.class);

        if (commonResp == null) {
            throw new HTestEngineException("获取覆盖率接口调用出错:" +host+obtainCoverageApi.getPath() );
        }
        if (commonResp.getCode() != 200) {
            throw new HTestEngineException(commonResp.getMessage());
        }
        CoverageCollectHandleResult collectHandleResult = JSON.parseObject(JSON.toJSONString(commonResp.getData()), CoverageCollectHandleResult.class);

        this.setResult(collectHandleResult);

        //行覆盖率落表
        String lineCoverage = collectHandleResult.getLineCoverage();
        AiGenerateFuzzingReqDO currentApiReq =  aiGenerateFuzzingReqService.findOne(paramDTO.getRunLogId(), paramDTO.getTaskId(),
                paramDTO.getCaseId(), paramDTO.getFuzzingId(),0);
        log.info("currentApiReq={}", currentApiReq);
        if(currentApiReq!=null){
            currentApiReq.setLineCoverage(lineCoverage);
            aiGenerateFuzzingReqService.update(currentApiReq);
        }

        return collectHandleResult;
    }


    //合并覆盖率
    public void mergeCoverage(Map<String,Object > configMap,ExecuteLastMetaDTO paramDTO,String lastFuzzingId) throws IOException {

        Object mergeExecApiObj = configMap.getOrDefault("merge_exec_api",null);
        if(mergeExecApiObj==null){
            throw new HTestEngineException("未配置 merge_exec_api");
        }
        HtestdemoConfigVO mergeExecApi = JSON.parseObject(JSON.toJSONString(mergeExecApiObj), HtestdemoConfigVO.class);

        Map<String, String> header = new HashMap<>();

        header.put("Content-Type", "application/json;charset=utf-8");

        Map<String, String> bodyParam = new HashMap<>();

        Object coverageParamObj = configMap.getOrDefault("generate_coverage_param", null);
        if (coverageParamObj == null) {
            throw new HTestEngineException("未配置 generate_coverage_param");
        }
        GenerateCoverageParam generateCoverageParam = JSON.parseObject(JSON.toJSONString(coverageParamObj), GenerateCoverageParam.class);

        String execFile1=String.format(generateCoverageParam.getExecFile1(),lastFuzzingId);
        String execFile2=String.format(generateCoverageParam.getExecFile2(),paramDTO.getFuzzingId());
        String mergedExecFile=String.format(generateCoverageParam.getMergedExecFile(),paramDTO.getFuzzingId());

        bodyParam.put("execFile1", execFile1);
        bodyParam.put("execFile2", execFile2);
        bodyParam.put("mergedExecFile", mergedExecFile);

        Integer responseCode = 200;
        String respText = "";
        String proxyApiExceptionMessage = null;
        //调用 htestdemo/obtain/coverage 获取覆盖率数据
        if ("prod".equals(appEnv)) {

            ProxySitApiReq req = new ProxySitApiReq();
            req.setHost(host);
            req.setPath(mergeExecApi.getPath());
            req.setMethod(mergeExecApi.getMethod());
            req.setHeaders(header);
            req.setBody(JSON.toJSONString(bodyParam));
            String proxyResp = HttpClientUtils.doPostJson(proxyApiUrl, null, null, JSON.toJSONString(req));
            CommonHttpResp commonHttpResp = JSON.parseObject(proxyResp, CommonHttpResp.class);
            responseCode = commonHttpResp.getHttpCode();
            respText = commonHttpResp.getRespText();
            proxyApiExceptionMessage = commonHttpResp.getExceptionMessage();
        } else {
            log.info("sit环境, 开始调用htestdemo平台合并覆盖率接口, url: {}",host+mergeExecApi.getPath());
            Response response = HttpClientUtils.request(host, mergeExecApi.getPath()
                    , mergeExecApi.getMethod(), header, null,  JSON.toJSONString(bodyParam));
            responseCode = response.code();
            respText = response.body().string();
            log.info("合并覆盖率调用结果: {}", respText);
        }

        if ("prod".equals(appEnv) && StringUtils.isNotEmpty(proxyApiExceptionMessage)) {
            throw new HTestEngineException("合并覆盖率接口调用出错:" + proxyApiExceptionMessage);
        }
        if (responseCode == null || responseCode != 200) {
            throw new HTestEngineException("合并覆盖率接口调用出错:" + host+mergeExecApi.getPath());
        }

        CommonResp commonResp = JSON.parseObject(respText, CommonResp.class);

        if (commonResp == null) {
            throw new HTestEngineException("合并覆盖率接口调用出错:" +host+mergeExecApi.getPath() );
        }
        if (commonResp.getCode() != 200) {
            throw new HTestEngineException(commonResp.getMessage());
        }

        log.info("合并覆盖率接口调用成功,{}",commonResp.getMessage());
    }

    @Override
    protected void saveResult(ExecuteLastMetaDTO paramDTO) {
        log.info("保存覆盖率数据到oss桶={}", JSON.toJSONString(paramDTO));
        CoverageCollectHandleResult result = this.getResult();

        if(result==null){
            return;
        }

        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(paramDTO.getRunLogId());
        logDetail.setType(LogDetailTypeEnum.API_COVERAGE_DATA.getCode());

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("coverageData", JSON.toJSONString(result));
        map.put("caseId",paramDTO.getCaseId());
        map.put("taskId",paramDTO.getTaskId());
        map.put("fuzzingId",paramDTO.getFuzzingId());
        map.put("runLogId", paramDTO.getRunLogId());
        logDetail.setContent(JSON.toJSONString(map));

        log.info("保存覆盖率数据,{} ",JSON.toJSONString(map));
        runLogDetailService.saveContentToOss(logDetail);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.COVERAGE_COLLECT.getCode();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.COVERAGE_COLLECT, this);
    }
}
