package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.common.req.QueryTaskCaseRunReq;
import cn.caijiajia.htestauto.common.vo.TaskCaseRunBatchEditVO;
import cn.caijiajia.htestauto.common.vo.TaskCaseRunVO;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TaskCaseRunMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.DateTimeUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Service
public class TaskCaseRunService {

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    @Resource
    private TaskCaseService taskCaseService;

    public void update(TaskCaseRunDO taskCaseRunDO) {
        taskCaseRunMapper.update(taskCaseRunDO);
    }

    /** 根据主键ID集合查询 */
    public List<TaskCaseRunDO> getByIds(List<Long> ids) {
        return CollectionUtils.isEmpty(ids) ? Collections.emptyList() : taskCaseRunMapper.getByIds(ids);
    }

    public List<TaskCaseRunDO> getByCaseId(Long caseId) {
        if(caseId==null){
            return null;
        }
        return taskCaseRunMapper.getByCaseId(caseId);
    }

    /** 根据任务和用例查询指定最新执行记录
     * @param taskId 任务ID
     * @param caseId 用例ID
     * @param env    环境
     * */
    public TaskCaseRunDO getByTaskIdAndCaseId(Long taskId, Long caseId, String env) {
        return taskCaseRunMapper.getByTaskIdAndCaseId(taskId, caseId, env);
    }

    /** 根据任务ID和用例ID集合查询最新的执行记录 */
    public List<TaskCaseRunDO> getByTaskIdAndCaseIds(Long taskId, List<Long> caseIds, List<Integer> caseTypes) {
        return taskCaseRunMapper.getByTaskIdAndCaseIds(taskId, caseTypes, caseIds);
    }

    /** 根据任务ID和用例ID删除 */
    public void deleteByTaskIdAndCaseId(Long taskId, Long caseId) {
        taskCaseRunMapper.deleteByTaskIdAndCaseId(taskId, caseId);
    }

    /** 用例添加默认未执行记录。方便查询任务中用例最新执行记录 */
    public void addDefaultData(Long taskId, Long caseId, Integer caseType, String env) {
        TaskCaseRunDO taskCaseRunDO = new TaskCaseRunDO();
        taskCaseRunDO.setTaskId(taskId);
        taskCaseRunDO.setCaseId(caseId);
        taskCaseRunDO.setCaseType(caseType);
        taskCaseRunDO.setRunEnv(env);
        taskCaseRunMapper.add(taskCaseRunDO);
    }

    /** 用例关联的所有任务，当在最新执行记录表中不存在时，初始化一条数据 */
    public void addDefaultDataForAllTask(Long caseId, Integer caseType, String env) {
        List<Long> taskIds = taskCaseService.getTaskIdByCaseId(caseId);
        if (CollectionUtils.isEmpty(taskIds)) {
            return;
        }
        for (Long taskId : taskIds) {
           TaskCaseRunDO taskCaseRunDO = taskCaseRunMapper.getByTaskIdAndCaseId(taskId, caseId, env);
           if (taskCaseRunDO == null) {
               this.addDefaultData(taskId, caseId, caseType, env);
           }
        }
    }

    /** 查询任务中用例最新执行记录 */
    public PageInfo<TaskCaseRunVO> queryTaskCaseRun(QueryTaskCaseRunReq req) {
        PageInfo<TaskCaseRunVO> finalResult = new PageInfo<>();

        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskCaseRunVO> result = taskCaseRunMapper.queryWithCase(req);
        result.forEach(taskCaseRunVO -> {
            taskCaseRunVO.setRunStartTime(DateTimeUtils.formatTimeStampToDatetime(taskCaseRunVO.getRunStart()));
            taskCaseRunVO.setRunEndTime(DateTimeUtils.formatTimeStampToDatetime(taskCaseRunVO.getRunEnd()));
        });
        PageInfo<TaskCaseRunVO> pageInfo =  CommonRespUtils.buildPageResult(result);
        BeanUtils.copyProperties(pageInfo, finalResult);
        finalResult.setList(result);
        return finalResult;
    }

    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        taskCaseRunMapper.deleteByCaseIds(caseIds);
    }

    @Transactional(rollbackOn = Exception.class)
    public void editTaskCaseRunFailResult(TaskCaseRunBatchEditVO req) {
        if (req == null) {
            throw new HTestAutoException("请求参不能为空");
        }
        if (CollectionUtils.isEmpty(req.getIds()) || req.getFailType() == null || StringUtils.isEmpty(req.getFailResult())) {
            throw new HTestAutoException("ID，失败类型，失败描述不能为空！");
        }
        for (Long id : req.getIds()) {
            TaskCaseRunDO taskCaseRunDO = taskCaseRunMapper.getById(id);
            if (taskCaseRunDO == null) {
                throw new HTestAutoException("用例执行记录不存在！");
            }
            taskCaseRunDO.setId(id);
            taskCaseRunDO.setFailType(req.getFailType());
            taskCaseRunDO.setFailResult(req.getFailResult());
            taskCaseRunDO.setUpdatedAt(null);
            taskCaseRunMapper.update(taskCaseRunDO);
        }
    }
}
