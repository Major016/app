package cn.caijiajia.htestauto.job;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.htestauto.service.CaseSetInfoService;
import cn.caijiajia.htestauto.service.mock.MockConfigService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.css.client.IJobProcessor;
import cn.caijiajia.schedulerplus.css.client.ProcessResult;
import cn.caijiajia.schedulerplus.css.core.TaskContext;
import cn.caijiajia.schedulerplus.css.entity.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/22 11:47
 * @description 执行集-CICD任务-状态同步JOB
 */

@Component
@Slf4j
public class StandardMockWhiteListJob implements IJobProcessor {

    @Resource
    private MockConfigService mockConfigService;

    @Resource
    private AppInfo appInfo;

    @Override
    public ProcessResult process(TaskContext taskContext) {
        if (!Env.prod.equals(appInfo.getEnv())) {
            try {
                JobInfo jobInfo = taskContext.getJobInfo();
                log.info("定时获取StandardMockWhiteList结果, jobId: {}", jobInfo);
                mockConfigService.getMockGrayScaleConfig();
            } catch (Exception e) {
                log.error("定时处理CICD任务执行结果异常=", e);
            }
        }
        return new ProcessResult(Boolean.TRUE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
