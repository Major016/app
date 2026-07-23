package cn.caijiajia.htestengine.job;

import cn.caijiajia.htestengine.service.TestAgentService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/9 14:48
 **/

@JobInfo
@Slf4j
public class MonitorAgentHeartbeatJob extends JobExecutor {

    @Autowired
    private TestAgentService testAgentService;

    @Override
    public JobResult execute(String externalData) {
        log.info("开始检测agent心跳状态");
        try {
            testAgentService.checkAgentHeartbeat();
        } catch (IOException e) {
            log.error("MonitorAgentHeartbeatJob execute error", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }



}
