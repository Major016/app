package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.enums.CaseTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestengine.domain.TaskCaseRunLog;
import cn.caijiajia.htestengine.mapper.TaskCaseRunLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Service
@Slf4j
public class TaskCaseRunLogService {

    @Resource
    private TaskCaseRunLogMapper taskCaseRunLogMapper;

    @Resource
    private CaseInfoService caseInfoService;

    public void update(TaskCaseRunLog taskCaseRunLog) {
        taskCaseRunLogMapper.updateByPrimaryKey(taskCaseRunLog);
    }

    public TaskCaseRunLog getById(Long id) {
        return taskCaseRunLogMapper.findByPrimaryKey(id);
    }

    /**
     * 从wait队列中弹出任务时，需要初始化为：未执行，否则，执行记录显示排队中
     * @param triggerRunDTOList
     */
    public void reSetLogRunStatus(List<TriggerRunDTO> triggerRunDTOList) {
        if (CollectionUtils.isEmpty(triggerRunDTOList)) {
            return;
        }
        for (TriggerRunDTO triggerRunDTO : triggerRunDTOList) {
            if (CaseTypeEnum.FLOW.getCode().equals(triggerRunDTO.getCaseType()) && CollectionUtils.isEmpty(triggerRunDTO.getSubCaseList())) {
                //流程用例，且其中的子用例列表为空，跳过
                continue;
            }
            TaskCaseRunLog runLog = new TaskCaseRunLog();
            runLog.setId(triggerRunDTO.getRunLogId());
            runLog.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
            taskCaseRunLogMapper.updateByPrimaryKey(runLog);
            if (CollectionUtils.isNotEmpty(triggerRunDTO.getSubCaseList())) {
                reSetLogRunStatus(triggerRunDTO.getSubCaseList());
            }
        }
    }

    public List<TaskCaseRunLog> getByParentLogId(Long parentLogId,Long taskId,Long caseId,Long excludeRunLogId) {
        Condition<TaskCaseRunLog> condition = new Condition<>(TaskCaseRunLog.class);
        condition.and().andEqual(TaskCaseRunLog::getParentRunLogId, parentLogId);
        condition.and().andEqual(TaskCaseRunLog::getTaskId, taskId);
        condition.and().andEqual(TaskCaseRunLog::getCaseId, caseId);
        //condition.and().andNotEqual(TaskCaseRunLog::getId, excludeRunLogId);
        Hints<TaskCaseRunLog> hints = new Hints<>();
        hints.addSort("id", Direction.ASC);
        return taskCaseRunLogMapper.findAllByConditionHints(condition,hints);
    }

    public TriggerRunDTO buildSubRunDTO(TriggerRunDTO subCaseRunDTO,Long runLogId) {

        TriggerRunDTO subRunDTO = new TriggerRunDTO();
        BeanUtils.copyProperties(subCaseRunDTO, subRunDTO);

        //获取runBy
        TaskCaseRunLog taskCaseRunLog = this.getById(subCaseRunDTO.getRunLogId());
        String runBy = taskCaseRunLog==null ? null : taskCaseRunLog.getRunBy();

        //子用例插入log记录
        Long subCaseLogId = this.addDefaultLog(subCaseRunDTO.getTaskId(), subCaseRunDTO.getCaseId(),
                runLogId, subCaseRunDTO.getEnv(), RunStatusEnum.NOT_RUN, ParameterThreadLocal.getName()==null ? runBy : ParameterThreadLocal.getName());

        subRunDTO.setRunLogId(subCaseLogId);
        return subRunDTO;
    }
    /** 开始执行时，初始化日志记录 */
    public Long addDefaultLog(Long taskId, Long caseId, Long parentLogId, String env, RunStatusEnum statusEnum,
                              String runBy) {
        TaskCaseRunLog runLog = new TaskCaseRunLog();
        runLog.setTaskId(taskId);
        runLog.setCaseId(caseId);
        runLog.setParentRunLogId(parentLogId);
        runLog.setRunEnv(env);
        runLog.setRunStatus(statusEnum.getCode());
        runLog.setRunBy(runBy);
        taskCaseRunLogMapper.save(runLog);
        return runLog.getId();
    }
}
