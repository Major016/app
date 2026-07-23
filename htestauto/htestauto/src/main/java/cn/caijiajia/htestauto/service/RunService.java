package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.DebugCaseReq;
import cn.caijiajia.htestauto.common.req.RunCaseReq;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.FlowSubCase;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import cn.caijiajia.htestauto.domain.TestAgent;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TaskCaseRunMapper;
import cn.caijiajia.htestauto.mapper.TestAgentMapper;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.annotation.Syntax;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
@Service
@Slf4j
public class RunService {

    @Resource
    private DistributeCoreService distributeCoreService;

    @Resource
    private FlowSubCaseService flowSubCaseService;

    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    @Resource
    private TestAgentMapper testAgentMapper;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private Configs configs;

    /** 任务中执行用例 */
    public void runTaskCase(RunCaseReq runCaseReq) {
        if (Boolean.FALSE.equals(runCaseReq.getAll()) && CollectionUtils.isEmpty(runCaseReq.getRunIds())) {
            throw new HTestAutoException("请选择用例！");
        }
        List<TaskCaseRunDO> taskCaseRunDOList = Boolean.TRUE.equals(runCaseReq.getAll()) ?
                taskCaseRunService.getByTaskIdAndCaseIds(runCaseReq.getTaskId(), null,
                        CaseTypeEnum.typeWithOutSub()) :
                taskCaseRunService.getByIds(runCaseReq.getRunIds());
        //执行前的准备动作
        //1.根据配置的环境，task_case_run_log中插入多条记录（状态初始化为排队中）；拿到log_id;
        //2.根据flowCaseRunMode，找到应该要执行的子用例
        runCaseCore(runCaseReq, taskCaseRunDOList, ParameterThreadLocal.getName());
    }

    private void runCaseCore(RunCaseReq runCaseReq, List<TaskCaseRunDO> taskCaseRunDOList, String runBy) {
        if (RunModeEnum.CONCURRENT.getCode().equals(runCaseReq.getRunMode())) {
            //并行执行
            for (TaskCaseRunDO runDO : taskCaseRunDOList) {
                distributeCoreService.distributeCase(ImmutableList.of(this.buildFinalTriggerParam(runDO, runCaseReq, runBy)));
            }
            return;
        }
        //串行执行
        //设置一个agent
        List<TriggerRunDTO> finalResult = new ArrayList<>();
        for (TaskCaseRunDO runDO : taskCaseRunDOList) {
            finalResult.add(this.buildFinalTriggerParam(runDO, runCaseReq, runBy));
        }
        distributeCoreService.distributeCase(finalResult);
    }

    /** 执行集中执行用例 */
    public void runTaskCaseFromCaseSet(RunCaseReq runCaseReq, List<CaseInfoDO> caseInfoDOList, String env, String runBy) {
        List<TaskCaseRunDO> taskCaseRunDOList = new ArrayList<>(caseInfoDOList.size());
        caseInfoDOList.forEach(caseInfoDO -> {
            TaskCaseRunDO taskCaseRunDO = new TaskCaseRunDO();
            taskCaseRunDO.setTaskId(runCaseReq.getTaskId());
            taskCaseRunDO.setCaseId(caseInfoDO.getId());
            taskCaseRunDO.setRunEnv(env);
            taskCaseRunDO.setCaseType(caseInfoDO.getType());
            taskCaseRunDOList.add(taskCaseRunDO);
            // 保存到task_case_run
            taskCaseRunMapper.add(taskCaseRunDO);
        });
        runCaseCore(runCaseReq, taskCaseRunDOList, runBy);
    }

    @Resource
    private TestAgentService testAgentService;

    private TriggerRunDTO buildSubRunDTO(String browserMode, Long needRunSubCaseId, TaskCaseRunDO runDO, Long runLogId, RunCaseReq req) {
        TriggerRunDTO subRunDTO = new TriggerRunDTO();
        subRunDTO.setTaskId(runDO.getTaskId());
        subRunDTO.setCaseId(needRunSubCaseId);
        subRunDTO.setEnv(runDO.getRunEnv());
        subRunDTO.setCaseType(CaseTypeEnum.SUB.getCode());
        //子用例插入log记录
        subRunDTO.setFlowCaseMode(req.getFlowCaseMode());
        Long subCaseLogId = taskCaseRunLogService.addDefaultLog(runDO.getTaskId(), needRunSubCaseId,
                runLogId, runDO.getRunEnv(), RunStatusEnum.NOT_RUN, ParameterThreadLocal.getName());
        subRunDTO.setRunLogId(subCaseLogId);
        subRunDTO.setRemoteHost(req.getRemoteHost());
        subRunDTO.setRemotePort(req.getRemotePort());
        subRunDTO.setGenerateId(req.getGenerateId());

        //subRunDTO.setNewBrowser(req.getNewBrowser());
        //子用例：默认从req中获取,debug模式有浏览器模式参数，run模式无浏览器模式参数
        browserMode=req.getBrowserMode();
        if(StringUtils.isEmpty(browserMode)){
            CaseInfoDO subCaseInfo = caseInfoService.getById(needRunSubCaseId);
            if(subCaseInfo!=null){
                browserMode=subCaseInfo.getBrowserMode();
            }else {
                log.error("subCaseInfo为null,needRunSubCaseId={}",needRunSubCaseId);
            }
        }
        subRunDTO.setBrowserMode(browserMode);
        return subRunDTO;
    }
    private TriggerRunDTO buildTriggerParam(TaskCaseRunDO runDO, Long runLogId, RunCaseReq req) {
        //查询caseInfo 获取entity_type
        CaseInfoDO caseInfoDO = caseInfoService.getById(runDO.getCaseId());
        Integer entityType = caseInfoDO==null?EntityTypeEnum.API.getCode():
                caseInfoDO.getEntityType()==null?EntityTypeEnum.API.getCode():caseInfoDO.getEntityType();

        //单用例-流程用例：默认从req中获取,debug模式有浏览器模式参数，run模式无浏览器模式参数
        String browserMode=req.getBrowserMode();
        //当browserMode为null时，从case_info中获取
        if(StringUtils.isEmpty(browserMode)){
            browserMode= caseInfoDO.getBrowserMode();
        }

        TriggerRunDTO result = new TriggerRunDTO();
        result.setEntityType(entityType);
        result.setTaskId(runDO.getTaskId());
        result.setCaseId(runDO.getCaseId());
        result.setEnv(runDO.getRunEnv());
        result.setCaseType(runDO.getCaseType());
        result.setRunLogId(runLogId);
        result.setFlowCaseMode(req.getFlowCaseMode());
        result.setRemoteHost(req.getRemoteHost());
        result.setRemotePort(req.getRemotePort());
        result.setGenerateId(req.getGenerateId());
        //result.setNewBrowser(req.getNewBrowser());
        result.setBrowserMode(browserMode);
        if (CaseTypeEnum.FLOW.getCode().equals(runDO.getCaseType())) {
            //找到需要执行的子用例
            List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseId(runDO.getCaseId());
            List<Long> allSubCaseIds = flowSubCases.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList());
            List<Long> needRunSubCaseIds = allSubCaseIds;
            if (FlowCaseRunModeEnum.CONTINUE_RUN.getCode().equals(req.getFlowCaseMode())) {
                //从上次失败或未执行的第一个子用例开始
                Long subCaseId = taskCaseRunLogService.getNotRunOrFailedSubCaseId(runDO.getTaskId(), runDO.getCaseId(), runDO.getRunEnv());
                if (subCaseId != null && subCaseId != 0) {
                    int index = allSubCaseIds.indexOf(subCaseId);
                    needRunSubCaseIds = allSubCaseIds.subList(index, allSubCaseIds.size());
                } else if (Objects.equals(subCaseId, 0L)) {
                    //上一次全部执行通过了，选择断点续跑，不应该执行
                    needRunSubCaseIds = Collections.emptyList();
                }
            }
            //组装子用例的数据
            List<TriggerRunDTO> subCaseRunDTOList = new ArrayList<>(needRunSubCaseIds.size());
            for (Long needRunSubCaseId : needRunSubCaseIds) {
                TriggerRunDTO subRunDTO = this.buildSubRunDTO(browserMode, needRunSubCaseId, runDO, runLogId, req);
                subCaseRunDTOList.add(subRunDTO);
                // 不需要AI生成的，不走下面逻辑,迁移到htestengine上生成
                /*if (Objects.equals(needRunSubCaseId, req.getGenerateId())) {
                    for (int i = 0; i < configs.getAgentConfigVO().getGenerateCaseNum(); i++) {
                        subCaseRunDTOList.add(this.buildSubRunDTO(browserMode, needRunSubCaseId, runDO, runLogId, req));
                    }
                }*/
                //subCaseRunDTOList.add(subRunDTO);
            }
            result.setSubCaseList(subCaseRunDTOList);
        }
        return result;
    }
    /** 根据触发参数和选中的最新执行记录，组装发送给执行引擎的最终执行参数 */
    private TriggerRunDTO buildFinalTriggerParam(TaskCaseRunDO runDO, RunCaseReq req, String runBy) {
        if (CaseTypeEnum.SINGLE.getCode().equals(runDO.getCaseType())) {
            Long runLogId = taskCaseRunLogService.addDefaultLog(runDO.getTaskId(), runDO.getCaseId(),
                    null, runDO.getRunEnv(), RunStatusEnum.NOT_RUN, runBy);
            // TODO： 单用例后期可考虑AI生成
            return this.buildTriggerParam(runDO, runLogId, req);
        }
        //1.根据flowCaseRunMode，判断流程用例是插入log记录，还是取上次的log记录
        Long runLogId;
        if (FlowCaseRunModeEnum.RE_RUN.getCode().equals(req.getFlowCaseMode())) {
            runLogId = taskCaseRunLogService.addDefaultLog(runDO.getTaskId(), runDO.getCaseId(), null,
                    runDO.getRunEnv(), RunStatusEnum.NOT_RUN, runBy);
        } else {
            //判断是否存在历史执行记录，没有则需要新增一条
            Long lastLogId = taskCaseRunLogService.getLatestLogId(runDO.getTaskId(), runDO.getCaseId(), runDO.getRunEnv());
            runLogId = lastLogId == null ? taskCaseRunLogService.addDefaultLog(runDO.getTaskId(), runDO.getCaseId(), null,
                    runDO.getRunEnv(), RunStatusEnum.NOT_RUN, runBy) : lastLogId;
        }
        //2.组装流程用例的参数，及其中的子用例参数
        // 流程子用例需要AI生成，需要提前将数据拼装好
        return this.buildTriggerParam(runDO, runLogId, req);
    }

    /** 用例调试 */
    public TriggerRunDTO debugTaskCase(DebugCaseReq debugCaseReq) {
        if (StringUtils.isNotEmpty(debugCaseReq.getRemoteHost())) {
            Condition<TestAgent> condition = new Condition<>(TestAgent.class);
            condition.and().andEqual(TestAgent::getIpAddress, debugCaseReq.getRemoteHost());
            condition.and().andEqual(TestAgent::getIpPort, debugCaseReq.getRemotePort());
            TestAgent testAgent =testAgentMapper.findOne(condition);
            if (Objects.nonNull(testAgent)) {
                if (testAgent.getStatus() != 1) {
                    throw new HTestAutoException("该机器已被占用！请重新选择机器~");
                }
            }
        }

        if (debugCaseReq.getTaskId() == null || debugCaseReq.getSubCaseId() == null) {
            throw new HTestAutoException("请选择任务或用例！");
        }
        if (Boolean.FALSE.equals(debugCaseReq.getAll()) && debugCaseReq.getCaseId() == null) {
            throw new HTestAutoException("请选择用例！");
        }
        TaskCaseRunDO caseRunDO = taskCaseRunMapper.getByTaskIdAndCaseId(debugCaseReq.getTaskId(), debugCaseReq.getCaseId(), EnvEnum.SIT.name());
        if (caseRunDO == null) {
            throw new HTestAutoException("请选择正确的用例！");
        }
        RunCaseReq runCaseReq =  new RunCaseReq();
        BeanUtils.copyProperties(debugCaseReq, runCaseReq);
        runCaseReq.setRunIds(ImmutableList.of(caseRunDO.getId()));
        //执行前的准备动作
        //1.根据配置的环境，task_case_run_log中插入多条记录（状态初始化为排队中）；拿到log_id;
        //2.根据flowCaseRunMode，找到应该要执行的子用例
        return debugCaseCore(debugCaseReq, runCaseReq, ImmutableList.of(caseRunDO), ParameterThreadLocal.getName());
    }

    private TriggerRunDTO debugCaseCore(DebugCaseReq debugCaseReq, RunCaseReq runCaseReq, List<TaskCaseRunDO> taskCaseRunDOList, String runBy) {
        TriggerRunDTO triggerRunDTO = this.buildFinalTriggerParam(taskCaseRunDOList.get(0), runCaseReq, runBy);
        List<TriggerRunDTO> subCaseList = new ArrayList<>(triggerRunDTO.getSubCaseList().size());
        // 1、当前调试第几个流程子用例，就执行该用例及前面所有子用例 ===> 后面改成调试哪个执行哪个用例
        // 2、当AI生成的用例，生成几个执行几个，包括他后面的子用例。可以不用忽略
        if (triggerRunDTO.getSubCaseList() != null && CollectionUtils.isNotEmpty(triggerRunDTO.getSubCaseList()) && debugCaseReq.getGenerateId() == null) {
            for (TriggerRunDTO subCase : triggerRunDTO.getSubCaseList()) {
                if (debugCaseReq.getSubCaseId().equals(subCase.getCaseId())) {
                    subCaseList.add(subCase);
                }
            }
            triggerRunDTO.setSubCaseList(subCaseList);
        } else if (triggerRunDTO.getSubCaseList() != null && CollectionUtils.isNotEmpty(triggerRunDTO.getSubCaseList()) && debugCaseReq.getGenerateId() != null) {
            for (TriggerRunDTO subCase : triggerRunDTO.getSubCaseList()) {
                if (debugCaseReq.getSubCaseId().equals(subCase.getCaseId())) {
                    List<TriggerRunDTO> filterSubCases = triggerRunDTO
                            .getSubCaseList().stream()
                            .filter(s -> s.getCaseId().equals(debugCaseReq.getGenerateId()))
                            .collect(Collectors.toList());
                    subCaseList.addAll(filterSubCases);
                    break;
                } else {
                    subCaseList.add(subCase);
                }
            }
            triggerRunDTO.setSubCaseList(subCaseList);
            // 添加agent最大循环次数信息， 默认取配置中的,该字段未用到
            //triggerRunDTO.setAgentLoopMaxNum(debugCaseReq.getAgentLoopMaxNum() != null ? debugCaseReq.getAgentLoopMaxNum() : configs.getAgentConfigVO().getAgentLoopMaxNum());
        }
        distributeCoreService.distributeCase(ImmutableList.of(triggerRunDTO));
        return triggerRunDTO;
    }
}
