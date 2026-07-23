package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.common.req.AttachTaskCaseReq;
import cn.caijiajia.htestauto.common.req.CaseBaseReq;
import cn.caijiajia.htestauto.common.req.QueryMyTaskListReq;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.domain.TaskCaseDO;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import cn.caijiajia.htestauto.dto.enums.CaseStatusEnum;
import cn.caijiajia.htestauto.dto.enums.CaseTypeEnum;
import cn.caijiajia.htestauto.dto.enums.EnvEnum;
import cn.caijiajia.htestauto.mapper.TaskCaseMapper;
import cn.caijiajia.htestauto.mapper.TaskCaseRunMapper;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@Service
public class TaskCaseService {

    @Resource
    private TaskCaseMapper taskCaseMapper;

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private TaskCaseService taskCaseService;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private HTestOneComp hTestOneComp;

    /** 根据任务查询关联的所有用例 */
    public List<TaskCaseDO> getByTaskId(Long taskId) {
        return taskCaseMapper.getByTaskId(taskId);
    }

    /** 查询用例关联的所有任务ID */
    public List<Long> getTaskIdByCaseId(Long caseId) {
        return taskCaseMapper.getTaskIdByCaseId(caseId);
    }

    public TaskCaseDO getByTaskIdAndCaseId(Long taskId, Long caseId) {
        List<TaskCaseDO> taskCaseDOS = taskCaseMapper.getByTaskIdAndCaseId(taskId, caseId);
        if(CollectionUtils.isNotEmpty(taskCaseDOS)){
            return taskCaseDOS.get(0);
        }
        return null;
    }

    public void update(TaskCaseDO taskCaseDO) {
        taskCaseMapper.update(taskCaseDO);
    }

    /** 保存任务和用例关联 */
    public void addTaskCase(Long taskId, Long caseId, Integer source, String createdBy) {
        TaskCaseDO taskCaseDO = new TaskCaseDO();
        taskCaseDO.setTaskId(taskId);
        taskCaseDO.setCaseId(caseId);
        taskCaseDO.setSource(source);
        taskCaseDO.setCreatedBy(createdBy);
        taskCaseDO.setUpdatedBy(createdBy);
        taskCaseMapper.add(taskCaseDO);
    }

    public void addTaskCaseWithStatus(Long taskId, Long caseId, Integer source, String createdBy) {
        TaskCaseDO taskCaseDO = new TaskCaseDO();
        taskCaseDO.setTaskId(taskId);
        taskCaseDO.setCaseId(caseId);
        taskCaseDO.setSource(source);
        taskCaseDO.setStatus(CaseStatusEnum.NOT_READY.getCode());
        taskCaseDO.setCreatedBy(createdBy);
        taskCaseDO.setUpdatedBy(createdBy);
        taskCaseMapper.add(taskCaseDO);
    }

    /** 保存任务和用例关联 */
    public void addTaskCase(AttachTaskCaseReq req) {
        if (CollectionUtils.isEmpty(req.getCaseBases())) {
            return;
        }
        // 1、查询任务关联的用例
        List<TaskCaseDO> taskCaseDOList = taskCaseService.getByTaskId(req.getTaskId());
        Set<Long> oldCaseIdSet = taskCaseDOList.stream().map(TaskCaseDO::getCaseId).collect(Collectors.toSet());

        req.getCaseBases().forEach(caseBase -> {
            //1、关联taskCase表
            if(!oldCaseIdSet.contains(caseBase.getCaseId())){
                this.addTaskCase(req.getTaskId(), caseBase.getCaseId(), req.getSource(), caseBase.getOwner());
            }
            //2、关联taskCaseRun表
            TaskCaseRunDO taskCaseRunDO = taskCaseRunMapper.getByTaskIdAndCaseId(req.getTaskId(), caseBase.getCaseId(), EnvEnum.SIT.name());
            if (taskCaseRunDO == null) {
                taskCaseRunService.addDefaultData(req.getTaskId(), caseBase.getCaseId(), caseBase.getType(), EnvEnum.SIT.name());
            }
        });
    }

    /** 移除任务和用例关联 */
    public List<Long> deleteTaskCase(Long taskId, List<Long> caseIds) {
        if (taskId == null || CollectionUtils.isEmpty(caseIds)) {
            return Collections.emptyList();
        }
        //判断caseId除了关联taskId之外，是否关联了其他taskId
        List<Long> deleteCaseIds=new ArrayList<>();
        if(CollectionUtils.isNotEmpty(caseIds)){
            caseIds.stream().forEach(caseId->{
                List<Long> taskIds = taskCaseService.getTaskIdByCaseId(caseId);
                if(CollectionUtils.isNotEmpty(taskIds)){
                    Set<Long> otherTaskIds = taskIds.stream()
                            .filter(t -> !t.equals(taskId))
                            .collect(Collectors.toSet());
                    if(CollectionUtils.isNotEmpty(otherTaskIds)){
                        //除了当前任务，其他任务还关联了该用例，则解除当前关联
                        //1、用例关系？ caseIds有问题，但不影响结果
                        taskCaseMapper.deleteTaskCase(taskId, ImmutableList.of(caseId));
//                        taskCaseMapper.deleteTaskCase(taskId, Collections.singletonList(caseId));
                        //2、删除用例执行表 taskCaseRun
                        taskCaseRunMapper.deleteByTaskIdAndCaseId(taskId,caseId);
                    }else{
                        //除了当前任务，无其他任务还关联了该用例，则删除当前关联和其他信息
                        deleteCaseIds.add(caseId);
                    }
                }

            });
            if(CollectionUtils.isNotEmpty(deleteCaseIds)){
                caseInfoService.deleteCase(deleteCaseIds);
                return deleteCaseIds;
            }else {
                return Collections.emptyList();
            }

        }else {
            return Collections.emptyList();
        }

    }

    /** 根据用例ID删除 */
    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        taskCaseMapper.deleteByCaseIds(caseIds);
    }

    public List<TaskInfoDTO> getApiChangedTaskList(QueryMyTaskListReq query) {
        return hTestOneComp.getAllTaskInfo(query);
    }


}
