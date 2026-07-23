package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.common.vo.CaseLogListVO;
import cn.caijiajia.htestauto.common.vo.CaseRunLogBaseVO;
import cn.caijiajia.htestauto.common.vo.RunLogInfoVO;
import cn.caijiajia.htestauto.common.vo.SubCaseRunLogBaseVO;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.CaseTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TaskCaseRunLogMapper;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Service
public class TaskCaseRunLogService {

    @Resource
    private TaskCaseRunLogMapper taskCaseRunLogMapper;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private FlowSubCaseService flowSubCaseService;

    public TaskCaseRunLog getById(Long id) {
        return taskCaseRunLogMapper.findByPrimaryKey(id);
    }

    /** 流程用例上一次执行记录ID */
    public Long getLatestLogId(Long taskId, Long flowCaseId, String env) {
        return taskCaseRunLogMapper.getLatestLogId(taskId, flowCaseId, env);
    }

    /** 上一次执行失败或者未执行的第一个子用例
     * @param taskId 任务ID
     * @param flowCaseId 流程用例ID
     * @param env 环境，DEV/SIT
     * @return 子用例ID，为null: 说明没有执行记录，需要全部执行
     * */
    public Long getNotRunOrFailedSubCaseId(Long taskId, Long flowCaseId, String env) {
        //流程用例上一次执行记录
        Long parentLogId = this.getLatestLogId(taskId, flowCaseId, env);
        if (parentLogId == null) {
            //从来没有执行过
            return null;
        }
        Condition<TaskCaseRunLog> condition = new Condition<>(TaskCaseRunLog.class);
        condition.and().andEqual(TaskCaseRunLog::getParentRunLogId, parentLogId);
        Hints<TaskCaseRunLog> hints = new Hints<>();
        //断点执行查询运行日志找到失败的用例执行记录，应当按执行记录id排序(或者创建时间)，不能按照case_id,case_id的大小不代表执行的先后顺序
        //hints.addSort("case_id", Direction.ASC);
        hints.addSort("id", Direction.ASC);
        //子用例上一次执行记录
        List<TaskCaseRunLog> taskCaseRunLogList = taskCaseRunLogMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(taskCaseRunLogList)) {
            //上一次没有执行记录，说明全部未执行
            return null;
        }
        //对taskCaseRunLogList分组，否则：升序-断点处永远是第一次断点执行第一个失败的用例；降序-断点处为最后一次执行最后一个失败的用例
        Map<Long, List<TaskCaseRunLog>> runLogMap = taskCaseRunLogList.stream().collect(Collectors.groupingBy(TaskCaseRunLog::getCaseId));
        //map是否按照流程用例正确的顺序？
        //查询flow_sub，按照sort升序
        List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseId(flowCaseId);
        if(CollectionUtils.isEmpty(flowSubCases)||runLogMap==null||runLogMap.isEmpty()){
            return null;
        }

        for(FlowSubCase flowSubCase : flowSubCases){
            List<TaskCaseRunLog> runLogs = runLogMap.get(flowSubCase.getSubCaseId());
            if(CollectionUtils.isEmpty(runLogs)){
                //找不到记录，代表为新增用例，则继续
                continue;
            }
            //对当前用例的列表按id降序，列表第一个为最新执行记录
            runLogs.sort((r1,r2)->r2.getId().compareTo(r1.getId()));
            TaskCaseRunLog runLog = runLogs.get(0);
            if (RunStatusEnum.NOT_RUN.getCode().equals(runLog.getRunStatus())
                    || RunStatusEnum.FAILED.getCode().equals(runLog.getRunStatus())) {
                return runLog.getCaseId();
            }
        }

        // 全SUCCESS-则全部执行通过了
        // 存在WAIT、RUNNING、代表上次执行未结束，本次断点续跑也不执行
        // 返回0代表选择断点续跑，不应该执行
        return 0L;

        //获取的是第一次断点执行第一个失败的用例
//        for (TaskCaseRunLog runLog : taskCaseRunLogList) {
//            if (RunStatusEnum.NOT_RUN.getCode().equals(runLog.getRunStatus())
//                    || RunStatusEnum.FAILED.getCode().equals(runLog.getRunStatus())) {
//                return runLog.getCaseId();
//            }
//        }
//        long successCount = taskCaseRunLogList.stream()
//                .filter(runLog -> RunStatusEnum.SUCCESS.getCode().equals(runLog.getRunStatus()))
//                .count();
//        if (successCount == taskCaseRunLogList.size()) {
//            //全部执行通过了
//            return 0L;
//        }
//        return null;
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

    /** 根据父执行ID查询 */
    public List<TaskCaseRunLog> getByParentLogId(Long parentLogId) {
        Condition<TaskCaseRunLog> condition = new Condition<>(TaskCaseRunLog.class);
        condition.and().andEqual(TaskCaseRunLog::getParentRunLogId, parentLogId);
        Hints<TaskCaseRunLog> hints = new Hints<>();
        hints.addSort("id", Direction.ASC);
        return taskCaseRunLogMapper.findAllByConditionHints(condition,hints);
    }

    /** 根据任务ID和用例ID查询所有执行记录
     * @param taskId 任务ID
     * @param caseId 用例ID
     * @param parentLogId 流程用例执行记录ID
     * */
    public CaseLogListVO getTaskCaseRunLog(Long taskId, Long caseId, Long parentLogId) {
        CaseLogListVO result = new CaseLogListVO();
        //1、查询流程用例的父记录条数或者单用例，按id排序，最新的在第一条
        List<TaskCaseRunLog> runLogs = taskCaseRunLogMapper.getByTaskAndCaseId(taskId, caseId, parentLogId);
        if (CollectionUtils.isEmpty(runLogs)) {
            return result;
        }

        //2、第一条为最后一条记录
        result.setLastLogId(runLogs.get(0).getId());

        CaseInfoDO caseInfoDO = caseInfoService.getById(caseId);
        //3、非流程用例，直接一条记录列表返回
        if (!CaseTypeEnum.FLOW.getCode().equals(caseInfoDO.getType())) {
            List<CaseRunLogBaseVO> runLogBaseVOList = runLogs.stream()
                    .map(runLog -> CaseRunLogBaseVO.builder()
                            .id(runLog.getId())
                            .caseType(caseInfoDO.getType())
                            .runStatus(runLog.getRunStatus())
                            .build())
                    .collect(Collectors.toList());
            result.setRunLogList(runLogBaseVOList);
            return result;
        }
        List<CaseRunLogBaseVO> runLogList = new ArrayList<>(runLogs.size());
        //4、若为流程用例，查询子用例信息，按子用例顺序sort
        List<FlowSubCase> subCaseList = flowSubCaseService.getByCaseId(caseId);

        for (TaskCaseRunLog runLog : runLogs) {
            CaseRunLogBaseVO caseLog = new CaseRunLogBaseVO();
            caseLog.setId(runLog.getId());
            caseLog.setRunStatus(runLog.getRunStatus());

            List<SubCaseRunLogBaseVO> subCaseLogList = new ArrayList<>();

            //4.1 该runLogId下的子用例执行记录，按id升序
            List<TaskCaseRunLog> subRunLogList = this.getByParentLogId(runLog.getId());

            if(CollectionUtils.isNotEmpty(subRunLogList)){
                //4.1 按照Id排序，得到的顺序就是执行顺序
                subRunLogList.sort((s1,s2)->s1.getId().compareTo(s2.getId()));

                //收集caseId：【保持顺序】并且【去重】
                List<Long> caseIdsOnRunOrder = subRunLogList.stream()
                        .filter(sub -> sub.getCaseId() != null)
                        .map(TaskCaseRunLog::getCaseId)
                        //把List去重,去除重复的caseId
                        .distinct()
                        .collect(Collectors.toList());

                //4.2 按caseId分组
                Map<Long, List<TaskCaseRunLog>> subCaseLogMap = subRunLogList.stream().collect(Collectors.groupingBy(TaskCaseRunLog::getCaseId));

                //4.3 该runLogId下，按照执行顺序Id由小到大展示
                //subRunLogList含有重复的id，
                caseIdsOnRunOrder.forEach(subCaseId->{
                    SubCaseRunLogBaseVO subCaseLog = new SubCaseRunLogBaseVO();
                    subCaseLog.setCaseId(subCaseId);
                    List<TaskCaseRunLog> sortSubCaseLog=subCaseLogMap.get(subCaseId)
                            //升序排序
                            .stream().sorted(Comparator.comparing(TaskCaseRunLog::getId))
                            .collect(Collectors.toList());
                    //那最后一个，即为最新执行记录
                    TaskCaseRunLog latestRunLog = sortSubCaseLog.get(sortSubCaseLog.size()-1);
                    subCaseLog.setId(latestRunLog.getId());
                    subCaseLog.setRunStatus(latestRunLog.getRunStatus());
                    subCaseLogList.add(subCaseLog);
                });

            }

            //之前，按子用例构造执行记录列表--废弃
       /*     subCaseList.forEach(subCase -> {
                SubCaseRunLogBaseVO subCaseLog = new SubCaseRunLogBaseVO();
                subCaseLog.setCaseId(subCase.getSubCaseId());
                if (subCaseLogMap.containsKey(subCase.getSubCaseId())) {
                    List<TaskCaseRunLog> sortSubCaseLog = subCaseLogMap.get(subCase.getSubCaseId())
                            .stream().sorted(Comparator.comparing(TaskCaseRunLog::getId))
                            .collect(Collectors.toList());
                    TaskCaseRunLog latestRunLog = sortSubCaseLog.get(sortSubCaseLog.size()-1);
                    subCaseLog.setId(latestRunLog.getId());
                    subCaseLog.setRunStatus(latestRunLog.getRunStatus());
                    subCaseLogList.add(subCaseLog);
                } else {
                    subCaseLog.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
                    subCaseLogList.add(subCaseLog);
                }
            });*/
            caseLog.setChildren(subCaseLogList);
            runLogList.add(caseLog);
        }
        result.setRunLogList(runLogList);
        return result;
    }

    /** 根据执行记录ID获取基本信息，若是流程用例，则包含子用例的信息 */
    public RunLogInfoVO getRunLogInfo(Long runLogId) {
        TaskCaseRunLog runLog = taskCaseRunLogMapper.selectByPrimaryKey(runLogId);
        CaseInfoDO caseInfoDO = caseInfoService.getById(runLog.getCaseId());
        RunLogInfoVO result = new RunLogInfoVO();
        BeanUtils.copyProperties(runLog, result);
        if (caseInfoDO != null) {
            result.setCaseName(caseInfoDO.getName());
            result.setCaseType(caseInfoDO.getType());
            result.setEntityType(caseInfoDO.getEntityType());
        }
        //获取子用例执行次数。因为流程用例支持继续执行，所以流程用例同一条执行记录，某个子用例可能存在多条记录
        Long parentLogId = runLog.getParentRunLogId();
        if (parentLogId != null) {
            int count = taskCaseRunLogMapper.getSubCaseCount(parentLogId, runLog.getCaseId());
            result.setRunTimes(count);
        }
        return result;
    }
    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        Condition<TaskCaseRunLog> condition = new Condition<>(TaskCaseRunLog.class);
        condition.and().andIn(TaskCaseRunLog::getCaseId, caseIds);
        taskCaseRunLogMapper.delete(condition);
    }

    /**
     * 根据流程用例执行记录ID或者单用例执行记录ID，获取执行记录Tree
     * @param runLogId 流程用例执行记录ID或者单用例执行记录ID
     * @param caseType 用例类型
     * @return 获取执行记录Tree结构
     */
    public CaseLogListVO getDebugCaseRunLog(Long runLogId, Integer caseType, Long subCaseId) {
        if (caseType == null || runLogId == null) {
            throw new HTestAutoException("执行Log或用例类型必填");
        }
        if (CaseTypeEnum.FLOW.getCode().equals(caseType)) {
            TaskCaseRunLog result = taskCaseRunLogMapper.findByPrimaryKey(runLogId);
            List<TaskCaseRunLog> subCaseLogList = this.getByParentLogId(runLogId);
            if (result == null || CollectionUtils.isEmpty(subCaseLogList)) {
                throw new HTestAutoException("未找到执行记录");
            }

            CaseRunLogBaseVO caseRunLogBaseVO = new CaseRunLogBaseVO();
            // 设置流程用例记录
            BeanUtils.copyProperties(result, caseRunLogBaseVO);
            // 当前调试第几个流程子用例，就返回该用例及前面所有子用例的记录
            List<SubCaseRunLogBaseVO> subCaseRunLogBaseVOList = new ArrayList<>(subCaseLogList.size());
            for (TaskCaseRunLog subCaseLog : subCaseLogList) {
                if (subCaseId != null && subCaseId.equals(subCaseLog.getCaseId())) {
                    SubCaseRunLogBaseVO subCaseRunLogBaseVO = new SubCaseRunLogBaseVO();
                    BeanUtils.copyProperties(subCaseLog, subCaseRunLogBaseVO);
                    subCaseRunLogBaseVOList.add(subCaseRunLogBaseVO);
                }
            }
            // 设置子用例记录
            caseRunLogBaseVO.setChildren(subCaseRunLogBaseVOList);
            CaseLogListVO caseLogListVO = new CaseLogListVO();
            // 组装结果
            caseLogListVO.setLastLogId(runLogId);
            caseLogListVO.setRunLogList(ImmutableList.of(caseRunLogBaseVO));
            return caseLogListVO;
        } else {
            TaskCaseRunLog result = taskCaseRunLogMapper.findByPrimaryKey(runLogId);
            if (result == null) {
                throw new HTestAutoException("未找到执行记录");
            }
            CaseRunLogBaseVO caseRunLogBaseVO = new CaseRunLogBaseVO();
            BeanUtils.copyProperties(result, caseRunLogBaseVO);
            caseRunLogBaseVO.setCaseType(caseType);
            CaseLogListVO caseLogListVO = new CaseLogListVO();
            caseLogListVO.setLastLogId(runLogId);
            caseLogListVO.setRunLogList(ImmutableList.of(caseRunLogBaseVO));
            return caseLogListVO;
        }
    }
}
