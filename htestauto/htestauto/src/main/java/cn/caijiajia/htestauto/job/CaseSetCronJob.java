package cn.caijiajia.htestauto.job;

import cn.caijiajia.htestauto.common.req.RunFromCICDReq;
import cn.caijiajia.htestauto.domain.CaseSetInfo;
import cn.caijiajia.htestauto.dto.enums.StatusEnum;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.mapper.CaseSetInfoMapper;
import cn.caijiajia.htestauto.service.CaseSetInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.css.client.IJobProcessor;
import cn.caijiajia.schedulerplus.css.client.ProcessResult;
import cn.caijiajia.schedulerplus.css.core.TaskContext;
import cn.caijiajia.schedulerplus.css.entity.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/5/23 19:47
 * @description 执行集-定时任务
 */

@Component
@Slf4j
public class CaseSetCronJob implements IJobProcessor {

    @Resource
    private CaseSetInfoMapper caseSetInfoMapper;

    @Resource
    private CaseSetInfoService caseSetInfoService;


    @Override
    public ProcessResult process(TaskContext taskContext) {
        JobInfo jobInfo = taskContext.getJobInfo();
        log.info("执行集-定时任务准备执行,执行集ID: {}", jobInfo.getId());
        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(jobInfo.getExtra());
        if (Objects.nonNull(caseSetInfo) && StatusEnum.VALID.getCode().equals(caseSetInfo.getStatus())) {
            RunFromCICDReq req = new RunFromCICDReq();
            caseSetInfoService.runCaseSetTask(TaskTypeEnum.REGRESSION_TIMED.getName(), req, caseSetInfo);
            return new ProcessResult(Boolean.TRUE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        return new ProcessResult(Boolean.FALSE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
