package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.ActionParamDetail;
import cn.caijiajia.htestauto.dto.ActionRunLogContent;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.common.vo.ExecuteDbVO;
import cn.caijiajia.htestengine.comp.SqlExecuteProxy;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.dto.redis.CaseActionBasicParam;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.StandardMockSceneMapper;
import cn.caijiajia.htestengine.service.CaseDataActionService;
import cn.caijiajia.htestengine.service.ConfDatasourceConnectService;
import cn.caijiajia.htestengine.service.ConfDatasourceService;
import cn.caijiajia.htestengine.utils.EncryptUtils;
import cn.caijiajia.htestengine.utils.EngineStringUtils;
import cn.caijiajia.htestengine.utils.JdbcUtils;
import cn.caijiajia.htestengine.utils.ThreadLocalUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/3/20
 * 后置动作处理
 */
@Component
@Slf4j
public class PostActionHandle extends AbstractHandle<PostActionInputParam, CaseActionHandleResultFlag> implements InitializingBean {

    @Resource
    private CaseDataActionService caseDataActionService;

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    protected ConfDatasourceConnectService confDatasourceConnectService;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private SqlExecuteProxy sqlExecuteProxy;

    @Value("${app.env}")
    private String appEnv;

    @Override
    protected CaseActionHandleResultFlag doHandle(Long flowCaseId, Long caseId, PostActionInputParam metaDTO) throws Exception {
        CaseActionHandleResultFlag finalResult = new CaseActionHandleResultFlag();
        List<CaseDataAction> postActions = caseDataActionService.getByCaseId(metaDTO.getCaseId(), metaDTO.getEnv(), CaseActionType.POST_ACTION);
        if (CollectionUtils.isEmpty(postActions)) {
            finalResult.setHasAction(false);
            return finalResult;
        }
        List<CaseActionHandleResult> postActionResult = new ArrayList<>(postActions.size());
        //所有检查点最终执行结果，是否通过
        Boolean assertResult = metaDTO.getAssertResult();

        for (CaseDataAction postAction : postActions) {
            Integer triggerMode = postAction.getTriggerMode();
            if ((PostActionTriggerEnum.ON_SUCCESS.getCode().equals(triggerMode) && !assertResult) ||
                    (PostActionTriggerEnum.ON_FAIL.getCode().equals(triggerMode) && assertResult)) {
                continue;
            }
            String postActionTriggerName = PostActionTriggerEnum.getNameByCode(triggerMode);
            log.info("caseId={},runLogId={},所有检查点最终结果={},后置动作执行时机={},执行后置动作ID={}", metaDTO.getCaseId(),
                    metaDTO.getRunLogId(), assertResult, postActionTriggerName, postAction.getId());
            ConfDatasource datasourceDO = confDatasourceService.getById(postAction.getDatasourceId());
            //不同type，对应不同的数据源操作，例如：mysql、dataphin、mongo等。当前只支持mysql
            ConfDatasourceConnect connectInfo = confDatasourceConnectService.getConnectInfo(postAction.getDatasourceId(), postAction.getEnv());
            String sql = postAction.getContent();
            String inputParam = postAction.getInputParam();
            String outputParam = postAction.getOutputParam();

            //------Start后置支持函数-------------------------------------------------
            Integer type = postAction.getType();
            if(type==3){
                //type=3为前置函数，inputParam的ValueDetail为函数体
                List<ParamValueDTO> paramValueDTOList = JSON.parseArray(inputParam, ParamValueDTO.class);
                for (ParamValueDTO paramValueDTO : paramValueDTOList) {
                    Object actualValue=null;
                    if (ValueTypeEnum.CONSTANT.getCode().equals(paramValueDTO.getValueType())) {
                        actualValue = paramValueDTO.getParamValue();
                    } else {
                        if(paramValueDTO.getValueDetail()!=null) {
                            ValueDetailResultDTO detailResultDTO = paramParseComp.parse(flowCaseId, caseId,postAction.getEnv(),null, null, paramValueDTO.getValueDetail(),null);
                            actualValue = detailResultDTO.getActualValue();
                        }
                    }
                    paramValueDTO.setActualValue(actualValue);
                }

                CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                caseActionHandleResult.setActionId(postAction.getId());
                caseActionHandleResult.setStatus(true);
                if (CollectionUtils.isNotEmpty(paramValueDTOList)) {
                    List<CaseActionBasicParam> inputParamList = new ArrayList<>();
                    paramValueDTOList.stream().forEach(paramValueDTO -> {
                        inputParamList.add(CaseActionBasicParam.builder()
                                .paramName(paramValueDTO.getParamName())
                                .actualValue(String.valueOf(paramValueDTO.getActualValue()))
                                .build());
                    });

                    caseActionHandleResult.setInputParam(inputParamList);
                }
                postActionResult.add(caseActionHandleResult);
                log.info("caseId={},runLogId={},执行前置动作函数: {}, 执行结果: {}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                        inputParam, caseActionHandleResult);

                continue;
            }

            // 前置Mock
            if(type==4){
                // 场景ID
                String sceneId = postAction.getContent();
                // 场景开关
                Long switchFlag = postAction.getDatasourceId();
                StandardMockScene standardMockScene = new StandardMockScene();
                standardMockScene.setId(Long.valueOf(sceneId));
                standardMockScene.setSwitchFlag(Math.toIntExact(switchFlag));
                int count = standardMockSceneMapper.updateByPrimaryKey(standardMockScene);
                CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                caseActionHandleResult.setActionId(postAction.getId());
                caseActionHandleResult.setStatus(count > 0);

                List<ParamValueDTO> paramValueDTOList = JSON.parseArray(inputParam, ParamValueDTO.class);

                if (CollectionUtils.isNotEmpty(paramValueDTOList)) {
                    List<CaseActionBasicParam> inputParamList = new ArrayList<>();
                    paramValueDTOList.forEach(paramValueDTO -> {
                        inputParamList.add(CaseActionBasicParam.builder()
                                .paramName(paramValueDTO.getParamName())
                                .actualValue(null)
                                .build());
                    });
                    caseActionHandleResult.setInputParam(inputParamList);
                }

                postActionResult.add(caseActionHandleResult);
                log.info("caseId={},runLogId={},执行前置动作Mock: {}, 执行结果: {}", metaDTO.getCaseId(), metaDTO.getRunLogId(), sceneId, caseActionHandleResult);
                redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId, postAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));
                continue;
            }

            //------End前置支持Mock  -------------------------------------------------

            //------End后置支持函数  -------------------------------------------------

            List<ParamValueDTO> outputParamValueDTOList = new ArrayList<>();
            if (StringUtils.isNotEmpty(outputParam)) {
                outputParamValueDTOList = JSON.parseArray(outputParam, ParamValueDTO.class);
            }
            String actualSql = sql;
            Map<String, Object> paramValueMap = new HashMap<>();
            if (StringUtils.isNotEmpty(inputParam)) {
                // 解析参数
                List<ParamValueDTO> paramValueDTOList = JSON.parseArray(inputParam, ParamValueDTO.class);
                for (ParamValueDTO paramValueDTO : paramValueDTOList) {
                    Object actualValue;
                    if (ValueTypeEnum.CONSTANT.getCode().equals(paramValueDTO.getValueType())) {
                        actualValue = paramValueDTO.getParamValue();
                    } else {
                        ValueDetailResultDTO detailResultDTO = paramParseComp.parse(flowCaseId, caseId, paramValueDTO.getValueDetail());
                        actualValue = detailResultDTO.getActualValue();
                    }
                    paramValueDTO.setActualValue(actualValue);
                    paramValueMap.put(paramValueDTO.getParamName(), actualValue);
                }
                actualSql = EngineStringUtils.replaceByMap(sql, paramValueMap);
            }
            JSONArray lastResult = new JSONArray();
            for (int i=0;i<postAction.getExecuteTime();i++) {
                if(connectInfo==null){
                    throw new HTestEngineException("数据源连接信息查询不到，请检查数据源配置信息");
                }
                String actualPassword = EncryptUtils.aesDecrypt(connectInfo.getPassword());
                //执行actualSql，转发到sit 环境执行。判断环境，只有prod环境才需要转发到sit
                List<String> outputParamNames = outputParamValueDTOList.stream().map(ParamValueDTO::getParamName).distinct().collect(Collectors.toList());
                try{
                    if ("prod".equals(appEnv)) {
                        lastResult = sqlExecuteProxy.executeSqlToSit(ExecuteDbVO.builder()
                                .url(connectInfo.getUrl())
                                .username(connectInfo.getUsername())
                                .password(actualPassword)
                                .script(actualSql)
                                .dbName(datasourceDO.getName())
                                .fields(outputParamNames)
                                .build()
                        );
                    } else {
                        lastResult = JdbcUtils.executeSQL(connectInfo.getUrl(), datasourceDO.getName(), connectInfo.getUsername(),
                                actualPassword, actualSql, outputParamNames);
                    }
                }catch (Exception e) {
                    ThreadLocalUtils.setSaveExceptionThreadLocal(this.getHandleType(), e);
                    log.warn("后置动作异常,caseId={},runLogId={},postAction={},e={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), postAction,e);
                    CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                    caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                    caseActionHandleResult.setActionId(postAction.getId());
                    caseActionHandleResult.setStatus(false);
                    postActionResult.add(caseActionHandleResult);
                    redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId,
                            postAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));
                    if (Boolean.FALSE.equals(caseActionHandleResult.isStatus())) {
                        log.info("后置动作异常,caseId={},runLogId={},postAction={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                                postAction);
                        //错误直接抛出
                        finalResult.setActionHandleResultList(postActionResult);
                        this.setResult(finalResult);//执行结果
                        return finalResult;
                    }
                }

            }
            CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
            caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
            caseActionHandleResult.setActionId(postAction.getId());
            caseActionHandleResult.setStatus(true);
            if (!paramValueMap.isEmpty()) {
                List<CaseActionBasicParam> inputParamList = new ArrayList<>();
                paramValueMap.forEach((key, value) ->
                        inputParamList.add(CaseActionBasicParam.builder()
                                .paramName(key)
                                .actualValue(String.valueOf(value))
                                .build()));
                caseActionHandleResult.setInputParam(inputParamList);
            }
            //同时保存输出参数
            if (!lastResult.isEmpty()) {
                Object firstRecord = lastResult.get(0);
                List<CaseActionBasicParam> outputParamList = new ArrayList<>();
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(firstRecord));
                for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                    outputParamList.add(CaseActionBasicParam.builder()
                            .paramName(entry.getKey())
                            .actualValue(String.valueOf(entry.getValue()))
                            .build());
                }
                caseActionHandleResult.setOutputParam(outputParamList);
            }
            postActionResult.add(caseActionHandleResult);
        }
        finalResult.setActionHandleResultList(postActionResult);
        this.setResult(finalResult);
        return finalResult;
    }

    @Override
    protected void saveResult(PostActionInputParam metaDTO) {
        CaseActionHandleResultFlag finalResult = this.getResult();
        //没有后置动作，无需保存该执行步骤的数据
        if (!finalResult.isHasAction()) {
            return;
        }
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(metaDTO.getRunLogId());
        runStep.setType(RunStepEnum.POST_ACTION.getCode());
        Long[] runTime = this.getRunTime();
        runStep.setRunStart(runTime[0]);
        runStep.setRunEnd(runTime[1]);
        runStep.setRunDuration(runTime[1] - runTime[0]);
        runStep.setRunStatus(RunStatusEnum.SUCCESS.getCode());
        runStep.setRunResult(SUCCESS_CN);
        if (this.getException() != null) {
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getException().getMessage());
        }
        //增加保存异常
        if(this.getSaveException()!=null){
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getSaveException().getMessage());
        }
        log.info("保存后置动作步骤信息,caseId={},runLogId={}", metaDTO.getCaseId(), metaDTO.getRunLogId());
        caseRunStepService.save(runStep);

        //2.保存run_log_detail，每个后置动作都需要保存一条记录
        if (CollectionUtils.isEmpty(finalResult.getActionHandleResultList())) {
            return;
        }
        //创建一个列表保存前置动作执行结果
        List<ActionRunLogContent> actionRunLogContentArrayList=new ArrayList<>();

        //落用例执行记录详情表 run_log_detail
        RunLogDetail runLogDetail = new RunLogDetail();
        runLogDetail.setRunLogId(metaDTO.getRunLogId());
        runLogDetail.setType(LogDetailTypeEnum.POST_ACTION.getCode());
        runLogDetail.setRunStatus(RunStatusEnum.SUCCESS.getCode());

        for (CaseActionHandleResult caseActionHandleResult : finalResult.getActionHandleResultList()) {

            if(!caseActionHandleResult.isStatus()){
                //当出现一条前置动作失败时，就落表run_log_detail 存状态失败
                runLogDetail.setRunStatus(RunStatusEnum.FAILED.getCode());
            }

            Long postActionId = caseActionHandleResult.getActionId();
            CaseDataAction caseDataAction = caseDataActionService.getById(postActionId);
            ConfDatasource confDatasource = confDatasourceService.getById(caseDataAction.getDatasourceId());

           /* RunLogDetail runLogDetail = new RunLogDetail();
            runLogDetail.setRunLogId(metaDTO.getRunLogId());
            runLogDetail.setType(LogDetailTypeEnum.POST_ACTION.getCode());
            runLogDetail.setRelationId(postActionId);
            runLogDetail.setRunStatus(caseActionHandleResult.isStatus() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());*/

            //组装前置动作执行详情content字段，实际为json格式
            ActionRunLogContent actionRunLogContent = new ActionRunLogContent();
            actionRunLogContent.setId(postActionId);
            actionRunLogContent.setType(caseDataAction.getType());
            actionRunLogContent.setName(caseDataAction.getName());
            actionRunLogContent.setEnv(metaDTO.getEnv());
            actionRunLogContent.setDatasourceId(caseDataAction.getDatasourceId());
            actionRunLogContent.setDatasourceName(confDatasource==null?null:confDatasource.getName());
            actionRunLogContent.setExecuteTime(caseDataAction.getExecuteTime());
            actionRunLogContent.setTriggerMode(caseDataAction.getTriggerMode());
            actionRunLogContent.setContent(caseDataAction.getContent());
            actionRunLogContent.setRunStatus(caseActionHandleResult.isStatus() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());

            List<CaseActionBasicParam> inputParamResult = caseActionHandleResult.getInputParam();
            Map<String, CaseActionBasicParam> inputResultMap = CollectionUtils.isEmpty(inputParamResult) ?
                    new HashMap<>() : inputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));

            List<CaseActionBasicParam> outputParamResult = caseActionHandleResult.getOutputParam();
            Map<String, CaseActionBasicParam> outputResultMap = CollectionUtils.isEmpty(outputParamResult) ?
                    new HashMap<>() : outputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));


            String inputParamStr = caseDataAction.getInputParam();
            String outputParamStr = caseDataAction.getOutputParam();
            if (StringUtils.isNotEmpty(inputParamStr)&&!inputResultMap.isEmpty()) {
                List<CaseActionParamDTO> inputParams = JSON.parseArray(inputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> inputParamWithActualValue = new ArrayList<>(inputParams.size());
                inputParams.forEach(caseActionParamDTO ->
                        inputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, inputResultMap.get(caseActionParamDTO.getParamName()).getActualValue())));
                actionRunLogContent.setInputParam(inputParamWithActualValue);
            }
            if (StringUtils.isNotEmpty(outputParamStr)&&!outputResultMap.isEmpty()) {
                List<CaseActionParamDTO> outputParams = JSON.parseArray(outputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> outputParamWithActualValue = new ArrayList<>(outputParams.size());
                outputParams.forEach(caseActionParamDTO ->
                        outputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, outputResultMap.get(caseActionParamDTO.getParamName()).getActualValue())));
                actionRunLogContent.setOutputParam(outputParamWithActualValue);
            }

            actionRunLogContentArrayList.add(actionRunLogContent);

        }

        log.info("执行,保存后置动作执行结果,caseId={},runLogId={},postActionRunLogContentArrayList={}", metaDTO.getCaseId(),
                metaDTO.getRunLogId(), actionRunLogContentArrayList);
        runLogDetailService.saveContentToOss(runLogDetail,actionRunLogContentArrayList);

        /*Long oldDetailId = runLogDetailService.getIdByRunLogId(metaDTO.getRunLogId(), LogDetailTypeEnum.POST_ACTION, null);
        if (oldDetailId == null) {
            log.info("执行,保存后置动作执行结果,caseId={},runLogId={},postActionRunLogContentArrayList={}", metaDTO.getCaseId(),
                    metaDTO.getRunLogId(), actionRunLogContentArrayList);
            runLogDetailService.saveContentToOss(runLogDetail,actionRunLogContentArrayList);
        } else {
            log.info("执行,更新后置动作执行结果,caseId={},runLogId={},postActionRunLogContentArrayList={}", metaDTO.getCaseId(),
                    metaDTO.getRunLogId(), actionRunLogContentArrayList);
            runLogDetail.setId(oldDetailId);
            runLogDetailService.updateContentToOss(runLogDetail,actionRunLogContentArrayList);
        }*/
    }

    private ActionParamDetail setParamDetail(CaseActionParamDTO caseActionParamDTO, String actualValue) {
        ActionParamDetail result = new ActionParamDetail();
        result.setParamName(caseActionParamDTO.getParamName());
        result.setParamValue(caseActionParamDTO.getParamValue());
        result.setValueType(caseActionParamDTO.getValueType());
        result.setValueDetail(caseActionParamDTO.getValueDetail());
        result.setActualValue(actualValue);
        return result;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.POST_ACTION, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.POST_ACTION.getCode();
    }
}
