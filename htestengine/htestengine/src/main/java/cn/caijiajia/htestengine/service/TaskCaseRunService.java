package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestengine.domain.TaskCaseRun;
import cn.caijiajia.htestengine.mapper.TaskCaseRunMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Service
public class TaskCaseRunService {

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    public TaskCaseRun getById(Long id) {
        return taskCaseRunMapper.findByPrimaryKey(id);
    }

    /** 根据标记查询唯一记录
     * @param taskId 任务ID
     * @param caseId 用例ID
     * @param caseType 用例类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseTypeEnum
     * @param runEnv 环境
     * */
    public TaskCaseRun get(Long taskId, Long caseId, Integer caseType, String runEnv) {
        Condition<TaskCaseRun> condition = new Condition<>(TaskCaseRun.class);
        condition.and().andEqual(TaskCaseRun::getTaskId, taskId);
        condition.and().andEqual(TaskCaseRun::getCaseId, caseId);
        condition.and().andEqual(TaskCaseRun::getCaseType, caseType);
        condition.and().andEqual(TaskCaseRun::getRunEnv, runEnv);
        return taskCaseRunMapper.findOne(condition);
    }

    public void update(TaskCaseRun taskCaseRun) {
        taskCaseRunMapper.updateByPrimaryKey(taskCaseRun);
    }
}
