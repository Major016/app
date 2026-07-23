package cn.caijiajia.htestauto.job;

import cn.caijiajia.htestauto.service.DistributeCoreService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/4/13
 * 用例排队扫描，定时任务
 */
@JobInfo
@Slf4j
public class CaseWaitRunJob extends JobExecutor {

    @Resource
    private DistributeCoreService distributeCoreService;

    @Override
    public JobResult execute(String externalData) {
        log.info("用例排队定时任务,尝试检测执行");
        distributeCoreService.distributeCaseFromRedis();
        distributeCoreService.distributeWebCaseFromRedis();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
