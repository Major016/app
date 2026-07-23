package cn.caijiajia.htestengine.core;

import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.CaseDataWithActualVO;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.common.vo.AgentConfigVO;
import cn.caijiajia.htestengine.common.vo.ExecutePythonVO;
import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.constant.RunConstant;
import cn.caijiajia.htestengine.core.handle.AbstractHandle;
import cn.caijiajia.htestengine.core.handle.HandleFactory;
import cn.caijiajia.htestengine.domain.AiGenerateFuzzingReqDO;
import cn.caijiajia.htestengine.domain.TaskCaseRun;
import cn.caijiajia.htestengine.domain.TaskCaseRunLog;
import cn.caijiajia.htestengine.domain.TestAgent;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.dto.execute.ExecuteLastMetaDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaResult;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.CaseInfoMapper;
import cn.caijiajia.htestengine.service.*;
import cn.caijiajia.htestengine.utils.NetworkUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Service
@Slf4j
public class ExecuteService {

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;

    @Resource
    private HandleFactory handleFactory;

    @Resource
    private PreHandleService preHandleService;

    @Resource
    private AutoPullWaitQueueService autoPullWaitQueueService;

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private TestAgentService testAgentService;

    @Resource
    private AiGenerateFuzzingReqService aiGenerateFuzzingReqService;

    @Resource
    private Configs configs;

    /** 执行用例 */
    public void executeCase(List<TriggerRunDTO> triggerRunDTOList) {
        log.info("engine开始执行用例, threadId={}", Thread.currentThread().getId());
        String localIp = NetworkUtils.getLocalIp();
        Integer type = EntityTypeEnum.API.getCode();
        String remoteHost="";
        String remotePort="";
        //判断是否为web用例
        if(CollectionUtils.isNotEmpty(triggerRunDTOList)){
            TriggerRunDTO runDTO = triggerRunDTOList.stream()
                    .filter(triggerRunDTO -> !EntityTypeEnum.API.getCode().equals(triggerRunDTO.getEntityType()))
                    .findFirst()
                    .orElse(null);

            if(runDTO != null){
               //web类型包含：WEB、JOB、DATA
               type= EntityTypeEnum.WEB.getCode();
               remoteHost = runDTO.getRemoteHost();
               remotePort = runDTO.getRemotePort();
            }
        }
        this.addExecuteTask(localIp, type);
        //this.addExecuteTask(localIp);
        for (TriggerRunDTO runDTO : triggerRunDTOList) {
            if (CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType()) && CollectionUtils.isEmpty(runDTO.getSubCaseList())) {
                //流程用例下，需要执行的子用例为空，跳过
                continue;
            }
            //更新用例状态为执行中，以及执行开始时间
            long startTime = System.currentTimeMillis();
            this.setRunLogStatus(runDTO.getRunLogId(), runDTO.getCaseType(), runDTO.getFlowCaseMode());
            //更新task_case_run，执行状态=执行中，开始执行时间=当前时间
            this.setTaskCaseRunStatus(runDTO, RunStatusEnum.RUNNING);
            if (CaseTypeEnum.SINGLE.getCode().equals(runDTO.getCaseType())) {
                //执行单用例
                ExecuteMetaResult finalResult = runMetaCaseCore(runDTO.getCaseId(), runDTO.getCaseId(), true, runDTO);
                this.cleanAllHandleThreadLocal();
                this.finishedRunLog(runDTO.getRunLogId(), finalResult.isSuccess(), finalResult.getMessage(),
                        runDTO.getCaseType(), runDTO.getFlowCaseMode(), startTime);
            } else if(CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType()) && CollectionUtils.isNotEmpty(runDTO.getSubCaseList())) {
                //执行流程用例，实际执行的是其中的子用例
                boolean flowCaseSuccess = true;//流程用例是否执行成功，及本次执行的子用例是否全部成功
                String flowCaseRunResultMsg = null;

                int subCaseCount = 0;
                boolean flag = false; //是否找到智能调试基准用例
                int loopNum = 0; //循环次数
                //for (TriggerRunDTO subCaseRunDTO : runDTO.getSubCaseList()) {
                for (int i=0 ;i< runDTO.getSubCaseList().size();i++) {
                    TriggerRunDTO subCaseRunDTO=runDTO.getSubCaseList().get(i);
                    this.setRunLogStatus(subCaseRunDTO.getRunLogId(), subCaseRunDTO.getCaseType(), runDTO.getFlowCaseMode());
                    //智能调试下，基准用例落表
                    if (Objects.equals(subCaseRunDTO.getGenerateId(), subCaseRunDTO.getCaseId())&&!flag) {
                        aiGenerateFuzzingReqService.insertBaseCase(subCaseRunDTO);
                        flag=true;//是否找到智能调试基准用例
                    }
                    boolean isFlowSubCaseLast = (subCaseCount == runDTO.getSubCaseList().size() - 1);
                    log.info("执行流程用例，实际执行的runDTO：{}", JSON.toJSONString(runDTO));
                    //subCaseRunDTO.setAgentLoopMaxNum(runDTO.getAgentLoopMaxNum());
                    ExecuteMetaResult finalResult = runMetaCaseCore(runDTO.getCaseId(), subCaseRunDTO.getCaseId(), isFlowSubCaseLast, subCaseRunDTO);
                    subCaseCount++;
                    this.cleanAllHandleThreadLocal();
                    log.info("caseId={},finalResult:{}", subCaseRunDTO.getCaseId(), JSON.toJSONString(finalResult));
                    if (!finalResult.isSuccess()) {
                        flowCaseSuccess = false;
                        flowCaseRunResultMsg = finalResult.getMessage();
                    }
                    this.finishedRunLog(subCaseRunDTO.getRunLogId(), finalResult.isSuccess(), finalResult.getMessage(),
                            runDTO.getCaseType(), runDTO.getFlowCaseMode(), startTime);

                    //当为智能生成用例模式时，【基准用例及其变异用例】直接返回成功，失败不卡流程
                    //只有【用例执行失败】且【不是基准用例】时，才会卡流程
                    if (!flowCaseSuccess && !Objects.equals(subCaseRunDTO.getCaseId(), runDTO.getGenerateId())) {
                        //子用例执行失败，后面的子用例不再执行
                        break;
                    }
                    //是最后一个且为智能调试模式
                    //循环次数包含第一次智能生成,第一个智能生成迁到htestengine
                    if(isFlowSubCaseLast && Objects.equals(subCaseRunDTO.getGenerateId(), subCaseRunDTO.getCaseId())){
                        AgentConfigVO agentConfigVO = configs.getAgentConfigVO();
                        if(agentConfigVO==null){
                            log.warn("agentConfigVO is null");
                            throw new HTestEngineException("agentConfigVO is null");
                        }
                        if(loopNum==agentConfigVO.getAgentLoopMaxNum()){
                             break;
                        }
                        //判断覆盖率是否通过
                       /* boolean isPass = coverageIsPass(agentConfigVO, subCaseRunDTO.getRunLogId(), runDTO.getTaskId(), subCaseRunDTO.getCaseId());
                        if(isPass){
                            break;
                        }*/
                        //在追加一批用例
                        appendTriggerParam(agentConfigVO,runDTO,subCaseRunDTO);
                        loopNum++;
                    }
                }
                //更新流程用例的runLog
                this.finishedRunLog(runDTO.getRunLogId(), flowCaseSuccess, flowCaseRunResultMsg, runDTO.getCaseType(),
                        runDTO.getFlowCaseMode(), startTime);
            }
            //更新task_case_run，即最新执行记录。只处理单用例+流程用例(子用例暂不处理)
            this.updateTaskCaseRunLatest(runDTO);
        }
        cleanCaseRedisData(triggerRunDTOList); //清除用例执行过程redis的中间数据
        log.info("engine: {},执行完成", localIp);
        //lessExecuteTask(localIp);
        this.lessExecuteTask(localIp, type);
        //收回agent资源
        if(EntityTypeEnum.WEB.getCode().equals(type)){
            this.freeAgentResource(remoteHost,remotePort);
        }
        autoPullWaitQueueService.autoPullWaitQueue();
    }

    public boolean coverageIsPass(AgentConfigVO agentConfigVO,Long runLogId,Long taskId,Long caseId) {
        //查找最后一个用例执行记录的覆盖率
        AiGenerateFuzzingReqDO lastOne = aiGenerateFuzzingReqService.findOne(runLogId, taskId, caseId, null, 0);
        if(lastOne == null){
            log.warn("没有找到最后一个用例的执行记录，runLogId={},taskId={},caseId={}",runLogId,taskId,caseId);
            throw new HTestEngineException("没有找到最后一个用例的执行记录");
        }

        double coverageThreshold = agentConfigVO.getCoverageThreshold();
        if(Double.parseDouble(lastOne.getLineCoverage())>=coverageThreshold){
            log.info("用例执caseId={}行成功，覆盖率{}大于等于{}",caseId,lastOne.getLineCoverage(),coverageThreshold);
            return true;
        }
        return false;
    }
    public void appendTriggerParam(AgentConfigVO agentConfigVO,TriggerRunDTO caseRunDTO,TriggerRunDTO subCaseRunDTO) {

        List<TriggerRunDTO> subCaseList = caseRunDTO.getSubCaseList();
        for (int i = 0; i < agentConfigVO.getGenerateCaseNum(); i++) {
            subCaseList.add(taskCaseRunLogService.buildSubRunDTO(subCaseRunDTO,caseRunDTO.getRunLogId()));
        }

    }


    public void freeAgentResource(String remoteHost,String remotePort){
        TestAgent testAgent = testAgentService.getOneByAddressAndPort(remoteHost,remotePort);
        if(testAgent!=null){
            testAgent.setStatus(AgentStatusEnum.FREE.getCode());
            testAgentService.update(testAgent);
        }
    }

    //用来给测试方法提供一个入口而已
    public ExecuteMetaResult runMetaCaseCoreTest(Long flowCaseId, Long caseId, TriggerRunDTO runDTO){
        ExecuteMetaResult executeMetaResult = runMetaCaseCore(flowCaseId, caseId, true, runDTO);
        this.cleanAllHandleThreadLocal();
        return executeMetaResult;
    }

    /** 执行用例核心逻辑，由各个处理器按照顺序执行
     * @param flowCaseId 流程用例ID
     * @param caseId     用例ID
     * 当为单用例，则flowCaseId=单用例ID，caseId=单用例ID
     *
     * @return 是否执行成功，中间是否出现异常或者所有检查点是否全部通过
     * */
    private ExecuteMetaResult runMetaCaseCore(Long flowCaseId, Long caseId, Boolean isFlowSubCaseLast, TriggerRunDTO runDTO) {
        //执行前的准备动作，初始化相关数据到run_log_detail中
        PreHandleResultDTO preHandleResultDTO = new PreHandleResultDTO();
        try {
            preHandleResultDTO = preHandleService.preHandle(runDTO);
        } catch (Exception e) {
            ExecuteMetaResult metaResult = new ExecuteMetaResult();
            metaResult.setSuccess(false);
            log.error("初始化保存用例相关数据出错:", e);
            metaResult.setMessage("初始化保存用例相关数据出错: " + e.getMessage());
            return metaResult;
        }

        ExecuteMetaResult executeMetaResult = new ExecuteMetaResult();

        ExecuteMetaDTO executeMetaDTO = new ExecuteMetaDTO();
        BeanUtils.copyProperties(runDTO, executeMetaDTO);
        // 设置用例实体类型，入口ID
        executeMetaDTO.setCaseEntityType(preHandleResultDTO.getCaseEntityType());
        executeMetaDTO.setEntryId(preHandleResultDTO.getEntryId());

        //1.前置动作处理器
        AbstractHandle<ExecuteMetaDTO, CaseActionHandleResultFlag> preActionHandle = handleFactory.getByType(RunStepEnum.PRE_ACTION);
        preActionHandle.handle(flowCaseId, caseId, executeMetaDTO);
        CaseActionHandleResultFlag preActionHandleResult = preActionHandle.getResult();
        log.info("caseId={},runLogId={},前置动作执行结果: {}", runDTO.getCaseId(), runDTO.getRunLogId(), JSON.toJSONString(preActionHandleResult));
        //1.1.判断前置动作是否执行成功
        Exception exception = preActionHandle.getException();
        Exception saveException = preActionHandle.getSaveException();
        if (exception != null || saveException != null) {
            setExecuteMetaResult(runDTO, exception, saveException, "执行前置动作", executeMetaResult);
            return executeMetaResult;
        }

        // API用例执行，需要组装请求处理，接口调用处理，应答解析处理，断言处理
        if (EntityTypeEnum.API.getCode().equals(preHandleResultDTO.getCaseEntityType())) {
            //2.编译用例处理器-API
            AbstractHandle<ExecuteMetaDTO, List<CaseDataWithActualVO>> buildCaseHandle = handleFactory.getByType(RunStepEnum.BUILD_CASE);
            buildCaseHandle.handle(flowCaseId, caseId, executeMetaDTO);
            List<CaseDataWithActualVO> reqParamActualList = buildCaseHandle.getResult();
            if (buildCaseHandle.getException() != null || buildCaseHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, buildCaseHandle.getException(), buildCaseHandle.getSaveException(), "编译用例", executeMetaResult);
                return executeMetaResult;
            }

            //3.组装请求处理器
            AbstractHandle<BuildRequestParamDTO, ApiRequestInfo> buildRequestHandle = handleFactory.getByType(RunStepEnum.BUILD_REQUEST);
            BuildRequestParamDTO buildRequestParamDTO = new BuildRequestParamDTO();
            BeanUtils.copyProperties(executeMetaDTO, buildRequestParamDTO);
            buildRequestParamDTO.setParamValues(reqParamActualList);
            buildRequestParamDTO.setApiDefinition(preHandleResultDTO.getApiDefinition());
            buildRequestHandle.handle(flowCaseId, caseId, buildRequestParamDTO);
            ApiRequestInfo apiRequestInfo = buildRequestHandle.getResult();
            if (buildRequestHandle.getException() != null || buildRequestHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, buildRequestHandle.getException(), buildRequestHandle.getSaveException(), "组装接口请求", executeMetaResult);
                return executeMetaResult;
            }

            //4.接口调用处理器
            AbstractHandle<ApiRequestInfo, ApiResponseWithRunInfo> sendRequestHandle = handleFactory.getByType(RunStepEnum.NETWORK);
            sendRequestHandle.handle(flowCaseId, caseId, apiRequestInfo);
            ApiResponseWithRunInfo apiResponseWithRunInfo = sendRequestHandle.getResult();
            //apiResponseWithRunInfo.setGenerateId(runDTO.getGenerateId());
            if (sendRequestHandle.getException() != null || sendRequestHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, sendRequestHandle.getException(), sendRequestHandle.getSaveException(), "接口调用", executeMetaResult);
                return executeMetaResult;
            }

            //5.应答解析处理器
            AbstractHandle<ApiResponseWithRunInfo, String> parseRespHandle = handleFactory.getByType(RunStepEnum.PARSE_RESP);
            apiResponseWithRunInfo.setApiDefinition(preHandleResultDTO.getApiDefinition());
            parseRespHandle.handle(flowCaseId, caseId, apiResponseWithRunInfo);
            String parseRespHandleResult = parseRespHandle.getResult();
            if (parseRespHandle.getException() != null || parseRespHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, parseRespHandle.getException(), parseRespHandle.getSaveException(), "应答解析", executeMetaResult);
                return executeMetaResult;
            }

            //6.断言处理器
            AbstractHandle<ApiResponseWithRunInfo, List<AssertHandleResult>> assertHandle = handleFactory.getByType(RunStepEnum.HANDLE_ASSERT);
            apiResponseWithRunInfo.setPassAndCheckList(preHandleResultDTO.getPassAndAssertList());
            assertHandle.handle(flowCaseId, caseId, apiResponseWithRunInfo);
            List<AssertHandleResult> assertHandleResult = assertHandle.getResult();
            long assertFailedCount = assertHandleResult.stream().filter(assertHandleResult1 -> !assertHandleResult1.getResult()).count();
            boolean allAssertPassed = assertFailedCount <= 0; //所有检查点是否全部通过
            if (assertHandle.getException() != null || assertHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, assertHandle.getException(), assertHandle.getSaveException(), "断言处理", executeMetaResult);
                return executeMetaResult;
            }

            //7.后置动作处理器
            AbstractHandle<PostActionInputParam, CaseActionHandleResultFlag> postActionHandle = handleFactory.getByType(RunStepEnum.POST_ACTION);
            PostActionInputParam postActionInputParam = new PostActionInputParam();
            BeanUtils.copyProperties(executeMetaDTO, postActionInputParam);
            postActionInputParam.setAssertResult(allAssertPassed);//所有检查点的最终执行结果，以此来判断后置动作执行时机
            postActionHandle.handle(flowCaseId, caseId, postActionInputParam);
            if (postActionHandle.getException() != null || postActionHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, postActionHandle.getException(), postActionHandle.getSaveException(), "后置动作处理", executeMetaResult);
                return executeMetaResult;
            }

            log.info("caseId={},generateId={},所有断言执行结果allAssertPassed={}",caseId,runDTO.getGenerateId(), allAssertPassed);
            //当为智能生成用例模式时，【基准用例及其变异用例】，断言结果不卡流程
            executeMetaResult.setSuccess(allAssertPassed);
            if (!allAssertPassed) {
                //去runStp表查 runLogId type=6
                executeMetaResult.setMessage("检查点未通过");
            }

            //8.AI生成的有效用例收集覆盖率
//            ExecuteLastMetaDTO executeLastMetaDTO = new ExecuteLastMetaDTO();
//            BeanUtils.copyProperties(executeMetaDTO, executeLastMetaDTO);
//            executeLastMetaDTO.setIsFlowSubCaseLast(isFlowSubCaseLast);
//            executeLastMetaDTO.setFuzzingId(apiRequestInfo.getHeader().get("X-CaseId"));
//            executeLastMetaDTO.setAgentLoopMaxNum(runDTO.getAgentLoopMaxNum());
//            log.info("executeLastMetaDTO={}", executeLastMetaDTO);
//            AbstractHandle<ExecuteLastMetaDTO, CoverageCollectHandleResult> coverageCollectHandle = handleFactory.getByType(RunStepEnum.COVERAGE_COLLECT);
//            coverageCollectHandle.handle(flowCaseId, caseId, executeLastMetaDTO);
//            CoverageCollectHandleResult coverageCollectHandleResult = coverageCollectHandle.getResult();
//
//            if (coverageCollectHandle.getException() != null || coverageCollectHandle.getSaveException() != null) {
//                setExecuteMetaResult(runDTO, coverageCollectHandle.getException(), coverageCollectHandle.getSaveException(), "获取覆盖率动作处理", executeMetaResult);
//                return executeMetaResult;
//            }


            return executeMetaResult;

        } else {
            //2.用例编译WEB
            AbstractHandle<ExecuteMetaDTO, TestEntityContentVO> buildEntityHandle = handleFactory.getByType(RunStepEnum.BUILD_ENTITY);
            buildEntityHandle.handle(flowCaseId, caseId, executeMetaDTO);
            TestEntityContentVO entityContentVo = buildEntityHandle.getResult();
            if (buildEntityHandle.getException() != null || buildEntityHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, buildEntityHandle.getException(), buildEntityHandle.getSaveException(), "编译模板", executeMetaResult);
                return executeMetaResult;
            }

            //3.组装脚本处理器
            AbstractHandle<BuildEntityParamDTO, TmplCodeInfo> entityAssembleHandle = handleFactory.getByType(RunStepEnum.ENTITY_ASSEMBLE);
            BuildEntityParamDTO buildEntityParamDTO = new BuildEntityParamDTO();
            BeanUtils.copyProperties(executeMetaDTO, buildEntityParamDTO);
            buildEntityParamDTO.setEntityContent(entityContentVo);
            buildEntityParamDTO.setTestEntity(preHandleResultDTO.getTestEntity());
            //buildEntityParamDTO.setNewBrowser(runDTO.getNewBrowser());
            buildEntityParamDTO.setBrowserMode(runDTO.getBrowserMode());
            entityAssembleHandle.handle(flowCaseId, caseId, buildEntityParamDTO);

            TmplCodeInfo tmplCodeInfo = entityAssembleHandle.getResult();
            if (entityAssembleHandle.getException() != null || entityAssembleHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, entityAssembleHandle.getException(), entityAssembleHandle.getSaveException(), "脚本组装", executeMetaResult);
                return executeMetaResult;
            }

            // 4、执行脚本处理器
            AbstractHandle<SendScriptParamDTO, Boolean> sendScriptHandle = handleFactory.getByType(RunStepEnum.ENTITY_RUN);
            SendScriptParamDTO sendScriptParamDTO = new SendScriptParamDTO();
            BeanUtils.copyProperties(executeMetaDTO, sendScriptParamDTO);
            sendScriptParamDTO.setRemoteHost(runDTO.getRemoteHost());
            sendScriptParamDTO.setRemotePort(runDTO.getRemotePort());
            sendScriptParamDTO.setEntityCodeDetail(tmplCodeInfo.getEntityCodeDetail());
            sendScriptHandle.handle(flowCaseId, caseId, sendScriptParamDTO);
            Boolean entityRunResult = sendScriptHandle.getResult();
            if (sendScriptHandle.getException() != null || sendScriptHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, sendScriptHandle.getException(), sendScriptHandle.getSaveException(), "脚本执行", executeMetaResult);
                return executeMetaResult;
            }

            // 步骤传值处理器-web
            AbstractHandle<ApiResponseWithRunInfo, List<AssertHandleResult>> assertHandle = handleFactory.getByType(RunStepEnum.HANDLE_ASSERT);

            ApiResponseWithRunInfo webWithRunInfo=new ApiResponseWithRunInfo();
            webWithRunInfo.setCaseId(caseId);
            webWithRunInfo.setRunLogId(runDTO.getRunLogId());
            webWithRunInfo.setEnv(runDTO.getEnv());
            webWithRunInfo.setPassAndCheckList(preHandleResultDTO.getPassAndAssertList());
            assertHandle.handle(flowCaseId, caseId, webWithRunInfo);
            List<AssertHandleResult> assertHandleResult = assertHandle.getResult();
            long assertFailedCount = assertHandleResult.stream().filter(assertHandleResult1 -> !assertHandleResult1.getResult()).count();
            boolean allAssertPassed = assertFailedCount <= 0; //所有检查点是否全部通过
            if (assertHandle.getException() != null || assertHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, assertHandle.getException(), assertHandle.getSaveException(), "断言处理", executeMetaResult);
                return executeMetaResult;
            }

            // 5.后置动作处理器
            AbstractHandle<PostActionInputParam, CaseActionHandleResultFlag> postActionHandle = handleFactory.getByType(RunStepEnum.POST_ACTION);
            PostActionInputParam postActionInputParam = new PostActionInputParam();
            BeanUtils.copyProperties(executeMetaDTO, postActionInputParam);
            log.info("runLogId为： {}， 用例为：{}, 脚本执行结果为: {}", postActionInputParam.getRunLogId(), postActionInputParam.getCaseId(), entityRunResult);
            postActionInputParam.setAssertResult(entityRunResult);//所有检查点的最终执行结果，以此来判断后置动作执行时机
//            postActionInputParam.setAssertResult(allAssertPassed);
            postActionHandle.handle(flowCaseId, caseId, postActionInputParam);
            if (postActionHandle.getException() != null || postActionHandle.getSaveException() != null) {
                setExecuteMetaResult(runDTO, postActionHandle.getException(), postActionHandle.getSaveException(), "后置动作处理", executeMetaResult);
                return executeMetaResult;
            }
            executeMetaResult.setSuccess(entityRunResult);
            if (!entityRunResult) {
                executeMetaResult.setMessage("脚本执行失败！");
            }
//            executeMetaResult.setSuccess(allAssertPassed);
//            if (!allAssertPassed) {
//                //去runStp表查 runLogId type=6
//                executeMetaResult.setMessage("检查点未通过");
//            }
            return executeMetaResult;
        }
//        else {
//            // TODO DB待完善
//            //其他类型用例暂不支持
//            executeMetaResult.setSuccess(false);
//            executeMetaResult.setMessage("不支持的用例类型");
//            return executeMetaResult;
//        }
    }

    /** 更新执行log的状态为执行中，执行时间=当前时间
     * 当caseType=流程用例，并且flowCaseMode=断点续跑，则不重新设置开始时间（因为runLogId实际为上次的id，已经有了开始时间）
     * */
    private void setRunLogStatus(Long runLogId, Integer caseType, Integer flowCaseMode) {
        TaskCaseRunLog oldRunLog = taskCaseRunLogService.getById(runLogId);
        TaskCaseRunLog runLog = new TaskCaseRunLog();
        runLog.setId(runLogId);
        runLog.setRunStatus(RunStatusEnum.RUNNING.getCode());
        if (CaseTypeEnum.FLOW.getCode().equals(caseType) && FlowCaseRunModeEnum.CONTINUE_RUN.getCode().equals(flowCaseMode)) {
            if (oldRunLog.getRunStart() == null) {
                //继续执行，但是之前没有执行记录，会在task_case_run_log中插入一条新的流程用例执行记录。此时runStart为空
                runLog.setRunStart(System.currentTimeMillis());
            } else {
                runLog.setRunStart(null);
            }
        } else {
            runLog.setRunStart(System.currentTimeMillis());
        }
        taskCaseRunLogService.update(runLog);
    }

    /** 开始执行，更新task_case_run中的执行状态=执行中，开始时间=当前时间 */
    private void setTaskCaseRunStatus(TriggerRunDTO runDTO, RunStatusEnum runStatusEnum) {
        TaskCaseRun taskCaseRun = taskCaseRunService.get(runDTO.getTaskId(), runDTO.getCaseId(), runDTO.getCaseType(),
                runDTO.getEnv());
        if (taskCaseRun != null) {
            TaskCaseRun newTaskCaseRun = new TaskCaseRun();
            newTaskCaseRun.setId(taskCaseRun.getId());
            newTaskCaseRun.setRunStatus(runStatusEnum.getCode());
            //单用例，或者流程用例，且流程用例执行模式=重新执行，更新开始执行时间=当前时间
            if (CaseTypeEnum.SINGLE.getCode().equals(runDTO.getCaseType())
                    || (CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType()) &&
                                    FlowCaseRunModeEnum.RE_RUN.getCode().equals(runDTO.getFlowCaseMode()))
            ) {
                newTaskCaseRun.setRunStart(System.currentTimeMillis());
            }

            taskCaseRunService.update(newTaskCaseRun);
        }
    }

    /** 执行完成后，更新执行结束时间、执行耗时、执行状态
     * 当caseType=流程用例，并且flowCaseMode=断点续跑，则耗时累加（因为断点续，runLogId为上次的ID）
     * @param runLogId 执行记录ID
     * @param success  是否执行成功
     * @param message  错误信息
     * @param caseType 用例类型
     * @see CaseTypeEnum
     * @param flowCaseMode 流程用例运行模式
     * @see FlowCaseRunModeEnum
     * @param thisStartTime 本次开始时间
     * */
    private void finishedRunLog(Long runLogId, boolean success, String message, Integer caseType, Integer flowCaseMode,
                                long thisStartTime) {
        TaskCaseRunLog runLog = taskCaseRunLogService.getById(runLogId);
        long oldDuration = runLog.getRunDuration() == null ? 0 : runLog.getRunDuration();
        long actualStartTime = runLog.getRunStart();
        long endTime = System.currentTimeMillis();
        if (CaseTypeEnum.FLOW.getCode().equals(caseType) && FlowCaseRunModeEnum.CONTINUE_RUN.getCode().equals(flowCaseMode)) {
            actualStartTime = thisStartTime;
        }
        long thisDuration = endTime - actualStartTime;
        long finalDuration = thisDuration;
        if (CaseTypeEnum.FLOW.getCode().equals(caseType) && FlowCaseRunModeEnum.CONTINUE_RUN.getCode().equals(flowCaseMode)) {
            finalDuration = thisDuration + oldDuration;
        }
        runLog.setRunStatus(success ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());
        runLog.setRunEnd(endTime);
        runLog.setRunDuration(finalDuration);
        if (success) {
            runLog.setRunResult(RunConstant.SUCCESS_CN);
        }
        if (StringUtils.isNotEmpty(message)) {
            runLog.setRunResult(message);
        }
        taskCaseRunLogService.update(runLog);
    }

    /** 更新task_case_run，及最新执行记录 */
    private void updateTaskCaseRunLatest(TriggerRunDTO runDTO) {
        TaskCaseRun taskCaseRun = taskCaseRunService.get(runDTO.getTaskId(), runDTO.getCaseId(), runDTO.getCaseType(),
                runDTO.getEnv());
        int curRunTimes = taskCaseRun.getRunTimes() == null ? 0 : taskCaseRun.getRunTimes();
        TaskCaseRunLog targetRunLog = taskCaseRunLogService.getById(runDTO.getRunLogId());
        taskCaseRun.setLastRunLogId(runDTO.getRunLogId());
        taskCaseRun.setRunBy(targetRunLog.getRunBy());
        taskCaseRun.setRunStart(targetRunLog.getRunStart());
        taskCaseRun.setRunEnd(targetRunLog.getRunEnd());
        taskCaseRun.setRunDuration(targetRunLog.getRunDuration());
        taskCaseRun.setRunStatus(targetRunLog.getRunStatus());
        taskCaseRun.setRunResult(targetRunLog.getRunResult());
        if (RunStatusEnum.SUCCESS.getCode().equals(targetRunLog.getRunStatus())) {
            taskCaseRun.setRunResult(RunConstant.SUCCESS_CN);
        }
        int newRunTimes = curRunTimes + 1;
        //流程用例，且其中的子用例执行模式为继续执行，则执行次数不变
        if (CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType())
                && FlowCaseRunModeEnum.CONTINUE_RUN.getCode().equals(runDTO.getFlowCaseMode())) {
            //继续执行，但是又没有执行过，当前执行次数为0
            newRunTimes = curRunTimes == 0 ? 1 : curRunTimes;
        }
        taskCaseRun.setRunTimes(newRunTimes);
        taskCaseRunService.update(taskCaseRun);
    }

    private void setExecuteMetaResult(TriggerRunDTO runDTO, Exception exception, Exception saveException, String stepInfo,
                                      ExecuteMetaResult executeMetaResult) {
        Exception target = exception != null ? exception : saveException;
        String format = String.format("caseId=%s,runLogId=%s,执行步骤【%s】出错", runDTO.getCaseId(), runDTO.getRunLogId(), stepInfo);
        log.warn(format, target);
        executeMetaResult.setSuccess(false);
        executeMetaResult.setMessage(target.getMessage());
//        executeMetaResult.setMessage(target.getMessage()!=null?target.getMessage():target.getCause().toString());
    }

    private synchronized void addExecuteTask(String localIp, Integer type) {
        if(EntityTypeEnum.API.getCode().equals(type)){
            this.addExecuteTask(localIp);
        }else if (EntityTypeEnum.WEB.getCode().equals(type)){
            this.addWebExecuteTask(localIp);
        }
    }

    /** 当前engine，执行任务数量 + 1 */
    private synchronized void addExecuteTask(String localIp) {
        String curCount = redisUtils.getMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp);
        Integer newCount = 1;
        redisUtils.setMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp, String.valueOf(newCount));
    }

    /** 当前web-engine，执行任务数量 + 1 */
    private synchronized void addWebExecuteTask(String localIp) {
        String curCount = redisUtils.getMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp);
        Integer newCount = 1;
        redisUtils.setMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp, String.valueOf(newCount));
    }
    /** 当前engine，执行任务数量 - 1 */
    private synchronized void lessExecuteTask(String localIp) {
        String curCount = redisUtils.getMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp);
        Integer newCount = Integer.parseInt(curCount) - 1;
        redisUtils.setMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, localIp, String.valueOf(newCount));
    }
    private synchronized void lessExecuteTask(String localIp, Integer type) {
        if(EntityTypeEnum.API.getCode().equals(type)){
            this.lessExecuteTask(localIp);
        }else if (EntityTypeEnum.WEB.getCode().equals(type)){
            this.lessWebExecuteTask(localIp);
        }
    }

    private void lessWebExecuteTask(String localIp) {
        String curCount = redisUtils.getMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp);
        Integer newCount = Integer.parseInt(curCount) - 1;
        redisUtils.setMapValue(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY, localIp, String.valueOf(newCount));
    }

    private void cleanAllHandleThreadLocal() {
        List<AbstractHandle> handles = handleFactory.getAllHandle();
        for (AbstractHandle handle : handles) {
            if (handle != null) {
                handle.removeAllThreadLocal();
            }
        }
    }

    /** 清除redis中执行用例的中间数据
     * @param caseId 单用例ID或者子用例ID
     * */
    private void cleanCaseRedisData(Long caseId) {
        //用例的请求参数实际值
        redisUtils.deleteKey(String.format(RunConstant.REQ_PARAM_REDIS_KEY_FORMAT, caseId));
        //用例的响应参数实际值
        redisUtils.deleteKey(String.format(RunConstant.API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
    }

    private void cleanCaseRedisData(List<TriggerRunDTO> triggerRunDTOList) {
        for (TriggerRunDTO runDTO : triggerRunDTOList) {
            if (CaseTypeEnum.SINGLE.getCode().equals(runDTO.getCaseType())) {
                cleanCaseRedisData(runDTO.getCaseId());
            } else if (CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType())) {
                List<TriggerRunDTO> subRunDTOList = runDTO.getSubCaseList();
                if (CollectionUtils.isNotEmpty(subRunDTOList)) {
                    for (TriggerRunDTO subRunDTO : subRunDTOList) {
                        cleanCaseRedisData(subRunDTO.getCaseId());
                    }
                }
            }
        }
    }

    /**
     * 异步执行python脚本
     * @param pythonVO python脚本执行参数
     */
    @Async("runPythonScript")
    public PythonReturnValue asyncExecutePythonScript(ExecutePythonVO pythonVO) {
        ExecutePythonUtils.execute(pythonVO.getFileMark(), pythonVO.getCodeDetail(), pythonVO.getParams(),pythonVO.getFileMarkAndModuleCodeMap());
        PythonReturnValue returnValue = new PythonReturnValue();
        returnValue.setCode(200);
        returnValue.setReturnValue("触发脚本执行成功！");
        return returnValue;
    }
    
}
