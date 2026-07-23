package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestengine.common.req.ProxySitApiReq;
import cn.caijiajia.htestengine.common.resp.CommonHttpResp;
import cn.caijiajia.htestengine.common.vo.AgentRunVo;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.dto.SendScriptParamDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;

import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/2 15:28
 */

@Component
@Slf4j
public class SendScriptHandle extends AbstractHandle<SendScriptParamDTO, Boolean> implements InitializingBean {

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.api.url}")
    private String proxyApiUrl;

    @Autowired
    private Configs configs;

    @Override
    protected Boolean doHandle(Long flowCaseId, Long caseId, SendScriptParamDTO sendScriptParamDTO) throws Exception {
        // 初始化步骤执行信息
        this.initCaseRunStep(sendScriptParamDTO);

        // 判断host及port，不为空则发送到对应的机器上
        if (sendScriptParamDTO.getRemoteHost() != null && sendScriptParamDTO.getRemotePort() != null) {
            Boolean runResult = sendScriptToRemoteMachine(sendScriptParamDTO);
            log.info("web自动化, runlogId: {}, 执行结果：{}", sendScriptParamDTO.getRunLogId(), runResult);
            this.setResult(runResult);
            return runResult;
        } else {
            log.info("web自动化执行脚本,无法获取host及port, runlogId:{},remoteHost:{}", sendScriptParamDTO.getRunLogId(), sendScriptParamDTO.getRemoteHost());
            // 2、判断host及port，为空则发送到固定闲置的机器上
            throw new HTestEngineException("已经进入分发执行脚本处理器，web自动化执行脚本,无法获取host及port");
        }
    }

    private Boolean sendScriptToRemoteMachine(SendScriptParamDTO sendScriptParamDTO) throws IOException, ExecutionException, InterruptedException, TimeoutException {
        Integer responseCode = 200;
        String respText = "";
        String proxyApiExceptionMessage = null;
        AgentRunVo agentRunVo = configs.getAgentRunVo();
        Map<String, String> header = new HashMap<>();
        Map<String, String> queryParam = new HashMap<>();
        header.put("Content-Type", "application/json;charset=utf-8");
        queryParam.put("runLogId", String.valueOf(sendScriptParamDTO.getRunLogId()));
        queryParam.put("caseId", String.valueOf(sendScriptParamDTO.getCaseId()));

        if ("prod".equals(appEnv)) {
            ProxySitApiReq req = new ProxySitApiReq();
            req.setHost(sendScriptParamDTO.getRemoteHost() + ":" + sendScriptParamDTO.getRemotePort());
            req.setPath(agentRunVo.getPath());
            req.setQueryParam(queryParam);
            req.setMethod(agentRunVo.getMethod());
            req.setHeaders(header);
            req.setBody(JSON.toJSONString(sendScriptParamDTO));
            String proxyResp = HttpClientUtils.doPostJson(proxyApiUrl, null, null, JSON.toJSONString(req));
            CommonHttpResp commonHttpResp = JSON.parseObject(proxyResp, CommonHttpResp.class);
            responseCode = commonHttpResp.getHttpCode();
            respText = commonHttpResp.getRespText();
            proxyApiExceptionMessage = commonHttpResp.getExceptionMessage();
        } else {
            log.info("sit环境,web自动化, 开始调用agent接口, url: {}", sendScriptParamDTO.getRemoteHost() + ":" +sendScriptParamDTO.getRemotePort());
            Response response = HttpClientUtils.request(sendScriptParamDTO.getRemoteHost() + ":" +sendScriptParamDTO.getRemotePort(), agentRunVo.getPath()
                    , agentRunVo.getMethod(), header, queryParam,  JSON.toJSONString(sendScriptParamDTO));
            log.info("web自动化response： {}", JSON.toJSONString(response));
            responseCode = response.code();
            log.info("接口调用成功, code: {}",  responseCode);
            respText = String.valueOf(response.body());
        }

        if ("prod".equals(appEnv) && StringUtils.isNotEmpty(proxyApiExceptionMessage)) {
            throw new HTestEngineException("接口调用出错:" + proxyApiExceptionMessage);
        }

        if (responseCode == null || responseCode != 200) {
            log.info("接口调用出错:" + sendScriptParamDTO.getRemoteHost() + ":" + sendScriptParamDTO.getRemotePort());
            throw new HTestEngineException("接口调用出错:" + sendScriptParamDTO.getRemoteHost() + ':' +sendScriptParamDTO.getRemotePort());
        }

        // 循环判断case_run_step结果，非终态时，则继续循环，最大超时时间300s,直到终态
        return waitRunResult(sendScriptParamDTO, agentRunVo);
    }

    private Boolean waitRunResult(SendScriptParamDTO sendScriptParamDTO, AgentRunVo agentRunVo) throws ExecutionException, InterruptedException, TimeoutException {
        // 创建一个调度线程池，用于周期性任务
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        // 创建一个单线程池，用于执行异步任务
        ExecutorService executor = Executors.newSingleThreadExecutor();

        // 提交一个任务到线程池中
        Future<Integer> future = executor.submit(() -> {
            // 创建一个 CompletableFuture 用于处理数据获取结果
            CompletableFuture<Integer> dataFuture = new CompletableFuture<>();

            // 定义一个任务，周期性地尝试获取数据
            Runnable task = new Runnable() {
                @Override
                public void run() {
                    CaseRunStep caseRunStep = caseRunStepService.getByRunLogIdAndType(sendScriptParamDTO.getRunLogId(), RunStepEnum.ENTITY_RUN.getCode());
                    log.info("轮训获取步骤执行结果，caseId: {}, runId: {},caseRunStep：{}", sendScriptParamDTO.getCaseId(), sendScriptParamDTO.getRunLogId(),caseRunStep);
                    if (caseRunStep != null && RunStatusEnum.getRunDoneStatusList().contains(caseRunStep.getRunStatus())) {
                        dataFuture.complete(caseRunStep.getRunStatus()); // 如果获取到数据，则完成 CompletableFuture
                    } else if (caseRunStep != null && RunStatusEnum.NOT_RUN.getCode().equals(caseRunStep.getRunStatus())) {
                        // 计算创建时间到现在时间差，如果大于30秒未收到start 状态，则直接结束
                        long duration = ChronoUnit.SECONDS.between(caseRunStep.getCreatedAt(), LocalDateTime.now());
                        if (duration > 30) {
                            dataFuture.complete(RunStatusEnum.FAILED.getCode());
                        }
                    }
                }
            };

            // 安排周期性任务，每 2 秒执行一次
            ScheduledFuture<?> scheduledFuture = scheduler.scheduleAtFixedRate(task, 0, agentRunVo.getIntervalTime(), TimeUnit.SECONDS);

            try {
                // 尝试在最大超时时间内获取数据
                return dataFuture.get(agentRunVo.getMaxTimeout(), TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                return RunStatusEnum.FAILED.getCode(); // 如果超时则返回失败
            } catch (CancellationException e) {
                return RunStatusEnum.FAILED.getCode(); // 如果任务被取消则返回失败
            } finally {
                scheduledFuture.cancel(false); // 任务完成后取消周期性任务
            }
        });

        try {
            // 获取异步任务的结果
            Integer statusCode = future.get(agentRunVo.getMaxTimeout(), TimeUnit.SECONDS);
            return RunStatusEnum.SUCCESS.getCode().equals(statusCode);
        } finally {
            // 清理资源
            executor.shutdownNow(); // 立即停止线程池中的所有任务
            scheduler.shutdown();   // 停止调度线程池
        }
    }

    public void initCaseRunStep(SendScriptParamDTO sendScriptParamDTO) {
        // 判断表里是否存在改条数据,存在则直接返回，不存在新增记录
        CaseRunStep caseRunStep = caseRunStepService.getByRunLogIdAndType(sendScriptParamDTO.getRunLogId(), RunStepEnum.ENTITY_RUN.getCode());
        log.info("初始化,已存在WEB脚本执行步骤信息，caseId:{}, runId: {}", sendScriptParamDTO.getCaseId(), sendScriptParamDTO.getRunLogId());
        if (Objects.nonNull(caseRunStep)) {
            return;
        }
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(sendScriptParamDTO.getRunLogId());
        runStep.setType(RunStepEnum.ENTITY_RUN.getCode());
        runStep.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        log.info("初始化模板用例执行步骤信息,caseId={},runLogId={}", sendScriptParamDTO.getCaseId(), sendScriptParamDTO.getRunLogId());
        caseRunStepService.save(runStep);
    }


    @Override
    protected void saveResult(SendScriptParamDTO sendScriptParamDTO) {
        // 判断表里是否存在改条数据,存在则直接返回，不存在新增记录
        CaseRunStep caseRunStep = caseRunStepService.getByRunLogIdAndType(sendScriptParamDTO.getRunLogId(), RunStepEnum.ENTITY_RUN.getCode());
        log.info("saveResult已存在WEB脚本执行步骤信息，caseId:{}, runId: {}", sendScriptParamDTO.getCaseId(), sendScriptParamDTO.getRunLogId());

        // 如果已执行完成，则直接返回
        if (Objects.nonNull(caseRunStep) && RunStatusEnum.getRunDoneStatusList().contains(caseRunStep.getRunStatus())) {
            return;
        }
        CaseRunStep runStep = new CaseRunStep();
        runStep.setId(caseRunStep.getId());
        runStep.setRunLogId(sendScriptParamDTO.getRunLogId());
        runStep.setType(RunStepEnum.ENTITY_RUN.getCode());
        Long[] runTime = this.getRunTime();
        runStep.setRunStart(runTime[0]);
        runStep.setRunEnd(runTime[1]);
        runStep.setRunDuration(runTime[1] - runTime[0]);
        runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
        runStep.setRunResult(RunStatusEnum.NOT_RUN.getCode().equals(caseRunStep.getRunStatus()) ? "脚本已发送到执行引擎，但引擎未正常执行脚本" : "脚本在执行过程中出现未知异常");
        if (this.getException() != null) {
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getException().getMessage());
        }
        log.info("保存模板用例执行信息,caseId={},runLogId={}", sendScriptParamDTO.getCaseId(), sendScriptParamDTO.getRunLogId());
        caseRunStepService.update(runStep);
    }


    @Override
    protected Integer getHandleType() {
        return RunStepEnum.ENTITY_RUN.getCode();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.ENTITY_RUN, this);
    }
}
