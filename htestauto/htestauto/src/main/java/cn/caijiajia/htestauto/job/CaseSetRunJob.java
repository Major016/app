package cn.caijiajia.htestauto.job;
import cn.caijiajia.htestauto.service.CaseSetInfoService;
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
public class CaseSetRunJob implements IJobProcessor {

    @Resource
    private CaseSetInfoService caseSetInfoService;

    @Override
    public ProcessResult process(TaskContext taskContext) {
        try {
            JobInfo jobInfo = taskContext.getJobInfo();
            log.info("定时处理CICD任务执行结果, jobId: {}", jobInfo.getId());
            caseSetInfoService.batchProcessCaseSetRunResults(jobInfo);
        } catch (Exception e) {
            log.error("定时处理CICD任务执行结果异常=", e);
        }
        return new ProcessResult(Boolean.TRUE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
