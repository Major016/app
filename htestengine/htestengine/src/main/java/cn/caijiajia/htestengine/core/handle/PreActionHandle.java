package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.ActionParamDetail;
import cn.caijiajia.htestauto.dto.ActionRunLogContent;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.common.vo.ExecuteDbVO;
import cn.caijiajia.htestengine.comp.SqlExecuteProxy;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.dto.CaseActionHandleResultFlag;
import cn.caijiajia.htestengine.dto.ParamValueDTO;
import cn.caijiajia.htestengine.dto.CaseActionHandleResult;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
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
import com.alibaba.fastjson.serializer.SerializerFeature;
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
 * @date 2024/2/2
 * 前置动作处理器，主要为执行前置动作中的数据库操作，需转发到sit环境的engine执行
 */
@Component
@Slf4j
public class PreActionHandle extends AbstractHandle<ExecuteMetaDTO, CaseActionHandleResultFlag> implements InitializingBean {

    @Resource
    private CaseDataActionService caseDataActionService;

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    private ConfDatasourceConnectService confDatasourceConnectService;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private SqlExecuteProxy sqlExecuteProxy;

    @Value("${app.env}")
    private String appEnv;

    /** 执行前置动作中sql操作，返回sql的查询结果。当执行多次，返回最后一次的结果。同时若一条sql返回多条记录，当前只取第一条
     * @return sql结果，示例：{"param1": "value1", "param2": "value2"}
     * */

    @Override
    public CaseActionHandleResultFlag doHandle(Long flowCaseId, Long caseId, ExecuteMetaDTO metaDTO) throws Exception {
        CaseActionHandleResultFlag finalResult = new CaseActionHandleResultFlag();
        List<CaseDataAction> preActions = caseDataActionService.getByCaseId(metaDTO.getCaseId(), metaDTO.getEnv(),
                CaseActionType.PRE_ACTION);
        if (CollectionUtils.isEmpty(preActions)) {
            log.info("caseId={},前置动作为空", metaDTO.getCaseId());
            finalResult.setHasAction(false);
            return finalResult;
        }
        //每个前置动作对应的执行结果数据，key: 前置动作ID，value: 执行结果，若存在多条，取第一条
        List<CaseActionHandleResult> preActionResult = new ArrayList<>(preActions.size());
        for (CaseDataAction preAction : preActions) {
            ConfDatasource datasourceDO = confDatasourceService.getById(preAction.getDatasourceId());
            //不同type，对应不同的数据源操作，例如：mysql、dataphin、mongo等。当前只支持mysql
            ConfDatasourceConnect connectInfo = confDatasourceConnectService.getConnectInfo(preAction.getDatasourceId(), preAction.getEnv());
            String sql = preAction.getContent();
            String inputParam = preAction.getInputParam();
            String outputParam = preAction.getOutputParam();

            //------Start前置支持函数--- 缺少异常捕获添加 this.setResult----------------------------------------------
            Integer type = preAction.getType();
            if(type==3){
                //type=3为前置函数，inputParam的ValueDetail为函数体
                List<ParamValueDTO> paramValueDTOList = JSON.parseArray(inputParam, ParamValueDTO.class);
                for (ParamValueDTO paramValueDTO : paramValueDTOList) {
                    Object actualValue=null;
                    if (ValueTypeEnum.CONSTANT.getCode().equals(paramValueDTO.getValueType())) {
                        actualValue = paramValueDTO.getParamValue();
                    } else {
                        if(paramValueDTO.getValueDetail()!=null) {
                            ValueDetailResultDTO detailResultDTO = paramParseComp.parse(flowCaseId, caseId,preAction.getEnv(), null, null, paramValueDTO.getValueDetail(),null);
                            actualValue = detailResultDTO.getActualValue();
                        }
                    }
                    paramValueDTO.setActualValue(actualValue);
                }

                CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                caseActionHandleResult.setActionId(preAction.getId());
                caseActionHandleResult.setStatus(true);
                if (CollectionUtils.isNotEmpty(paramValueDTOList)) {
                    List<CaseActionBasicParam> inputParamList = new ArrayList<>();
                    paramValueDTOList.stream().forEach(paramValueDTO -> {
                        inputParamList.add(CaseActionBasicParam.builder()
                                .paramName(paramValueDTO.getParamName())
                                .actualValue(String.valueOf(paramValueDTO.getActualValue()))
                                .build());

                        //前置动作的输入参数按条存入redis
                        redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT_2, flowCaseId,
                                preAction.getActionKey(),"1",paramValueDTO.getParamName()),String.valueOf(paramValueDTO.getActualValue()));
                    });

                    caseActionHandleResult.setInputParam(inputParamList);
                }
                preActionResult.add(caseActionHandleResult);
                log.info("caseId={},runLogId={},执行前置动作函数: {}, 执行结果: {}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                        inputParam, caseActionHandleResult);
                redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId,
                        preAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));

                continue;
            }

            //------End前置支持函数  -------------------------------------------------

            // 前置Mock
            if(type==4){
                // 场景ID
                String sceneId = preAction.getContent();
                // 场景开关
                Long switchFlag = preAction.getDatasourceId();
                StandardMockScene standardMockScene = new StandardMockScene();
                standardMockScene.setId(Long.valueOf(sceneId));
                standardMockScene.setSwitchFlag(Math.toIntExact(switchFlag));
                int count = standardMockSceneMapper.updateByPrimaryKey(standardMockScene);

                CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                caseActionHandleResult.setActionId(preAction.getId());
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

                preActionResult.add(caseActionHandleResult);
                log.info("caseId={},runLogId={},执行前置动作Mock: {}, 执行结果: {}", metaDTO.getCaseId(), metaDTO.getRunLogId(), sceneId, caseActionHandleResult);
                redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId, preAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));
                continue;
            }

            //------End前置支持Mock  -------------------------------------------------

            List<ParamValueDTO> outputParamValueDTOList = new ArrayList<>();
            if (StringUtils.isNotEmpty(outputParam)) {
                outputParamValueDTOList = JSON.parseArray(outputParam, ParamValueDTO.class);
            }
            String actualSql = sql;
            Map<String, Object> paramValueMap = new HashMap<>();
            if (StringUtils.isNotEmpty(inputParam)) {
                // 解析入参参数，替换sql脚本的入参为实际值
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
            for (int i=0;i<preAction.getExecuteTime();i++) {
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
                    log.warn("前置动作异常,caseId={},runLogId={},preAction={},e={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), preAction,e);
                    CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
                    caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
                    caseActionHandleResult.setActionId(preAction.getId());
                    caseActionHandleResult.setStatus(false);
                    preActionResult.add(caseActionHandleResult);
                    redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId,
                            preAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));
                    if (Boolean.FALSE.equals(caseActionHandleResult.isStatus())) {
                        log.info("前置动作异常,caseId={},runLogId={},preAction={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                                preAction);
                        //错误直接抛出
                        finalResult.setActionHandleResultList(preActionResult);
                        this.setResult(finalResult);//执行结果
                        return finalResult;

                    }

                }
            }
            // 一个前置查询sql，可能返回多条记录。当前使用时，只取第一条
            //0 设置结果runLogId、ActionId、Status
            //List<CaseActionHandleResult> preActionResult = new ArrayList<>(preActions.size());
            CaseActionHandleResult caseActionHandleResult = new CaseActionHandleResult();
            caseActionHandleResult.setRunLogId(metaDTO.getRunLogId());
            caseActionHandleResult.setActionId(preAction.getId());
            caseActionHandleResult.setStatus(true);
            //1 同时保存输入参数 InputParam
            if (!paramValueMap.isEmpty()) {
                List<CaseActionBasicParam> inputParamList = new ArrayList<>();
                paramValueMap.forEach((key, value) ->{
                            inputParamList.add(CaseActionBasicParam.builder()
                                    .paramName(key)
                                    .actualValue(String.valueOf(value))
                                    .build());
                    //前置动作的输入参数按条存入redis
                    redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT_2, flowCaseId,
                            preAction.getActionKey(),"1",key),String.valueOf(value));
                        });

                caseActionHandleResult.setInputParam(inputParamList);

            }
            //2 同时保存输出参数 OutputParam
            if (!lastResult.isEmpty()) {
                Object firstRecord = lastResult.get(0);
                List<CaseActionBasicParam> outputParamList = new ArrayList<>();
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(firstRecord));
                for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
                    outputParamList.add(CaseActionBasicParam.builder()
                            .paramName(entry.getKey())
                            .actualValue(String.valueOf(entry.getValue()))
                            .build());
                    //前置动作的输出参数按条存入redis
                    redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT_2, flowCaseId,
                            preAction.getActionKey(),"2",entry.getKey()), String.valueOf(entry.getValue()));
                }
                caseActionHandleResult.setOutputParam(outputParamList);
            }
            preActionResult.add(caseActionHandleResult);
            log.info("caseId={},runLogId={},执行前置动作实际sql: {}, 执行结果: {}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                    actualSql, lastResult.toJSONString());
            redisUtils.setCaseParamValue(String.format(ACTION_REDIS_KEY_FORMAT, flowCaseId,
                    preAction.getActionKey()), JSON.toJSONString(caseActionHandleResult));

        }
        finalResult.setActionHandleResultList(preActionResult);
        this.setResult(finalResult);//执行结果
        return finalResult;
    }

    @Override
    public void saveResult(ExecuteMetaDTO metaDTO) {
        CaseActionHandleResultFlag finalResult = this.getResult();
        //finalResult为空，也会抛异常
        //不存在前置动作，无需保存该执行步骤的数据
        if (!finalResult.isHasAction()) {
            return;
        }
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(metaDTO.getRunLogId());
        runStep.setType(RunStepEnum.PRE_ACTION.getCode());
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
        log.info("保存前置动作步骤信息,runLogId={}", metaDTO.getRunLogId());
        caseRunStepService.save(runStep);

        //2.保存run_log_detail，每个前置动作都需要保存一条记录
        if (CollectionUtils.isEmpty(finalResult.getActionHandleResultList())) {
            return;
        }
        //创建一个列表保存前置动作执行结果
        List<ActionRunLogContent> actionRunLogContentArrayList=new ArrayList<>();

        //落用例执行记录详情表 run_log_detail
        RunLogDetail runLogDetail = new RunLogDetail();
        runLogDetail.setRunLogId(metaDTO.getRunLogId());
        runLogDetail.setType(LogDetailTypeEnum.PRE_ACTION.getCode());
        runLogDetail.setRunStatus(RunStatusEnum.SUCCESS.getCode());
        for (CaseActionHandleResult caseActionHandleResult : finalResult.getActionHandleResultList()) {

            if(!caseActionHandleResult.isStatus()){
                //当出现一条前置动作失败时，就落表run_log_detail 存状态失败
                runLogDetail.setRunStatus(RunStatusEnum.FAILED.getCode());
            }
            Long preActionId = caseActionHandleResult.getActionId();
            CaseDataAction caseDataAction = caseDataActionService.getById(preActionId);
            ConfDatasource confDatasource = confDatasourceService.getById(caseDataAction.getDatasourceId());

//            runLogDetail.setRelationId(preActionId);
//            runLogDetail.setRunStatus(caseActionHandleResult.isStatus() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());

            //组装前置动作执行详情content字段，实际为json格式
            ActionRunLogContent actionRunLogContent = new ActionRunLogContent();
            actionRunLogContent.setId(preActionId);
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
                    new HashMap<>(): inputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));

            List<CaseActionBasicParam> outputParamResult = caseActionHandleResult.getOutputParam();
            Map<String, CaseActionBasicParam> outputResultMap = CollectionUtils.isEmpty(outputParamResult) ?
                    new HashMap<>() : outputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));

            String inputParamStr = caseDataAction.getInputParam();
            String outputParamStr = caseDataAction.getOutputParam();
            if (StringUtils.isNotEmpty(inputParamStr)&&!inputResultMap.isEmpty()) {
                List<CaseActionParamDTO> inputParams = JSON.parseArray(inputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> inputParamWithActualValue = new ArrayList<>(inputParams.size());
                inputParams.forEach(caseActionParamDTO ->{
                    if(inputResultMap.get(caseActionParamDTO.getParamName())!=null){
                        inputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, inputResultMap.get(caseActionParamDTO.getParamName()).getActualValue()));
                    }

                });
                actionRunLogContent.setInputParam(inputParamWithActualValue);
            }
            if (StringUtils.isNotEmpty(outputParamStr)&&!outputResultMap.isEmpty()) {
                List<CaseActionParamDTO> outputParams = JSON.parseArray(outputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> outputParamWithActualValue = new ArrayList<>(outputParams.size());
                outputParams.forEach(caseActionParamDTO ->{
                    if(outputResultMap.get(caseActionParamDTO.getParamName())!=null){
                        outputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, outputResultMap.get(caseActionParamDTO.getParamName()).getActualValue()));
                    }
                });
                /*outputParams.forEach(caseActionParamDTO ->
                    outputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, outputResultMap.get(caseActionParamDTO.getParamName()).getActualValue())));*/
                actionRunLogContent.setOutputParam(outputParamWithActualValue);
            }
            //runLogDetail.setContent(JSON.toJSONString(actionRunLogContent, SerializerFeature.DisableCircularReferenceDetect));

            /*log.info("保存前置动作执行详情, caseId={},runLogId={},actionId={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                    preActionId);*/

            actionRunLogContentArrayList.add(actionRunLogContent);

        }

        log.info("执行,保存前置动作执行结果,caseId={},runLogId={},finalResult={}", metaDTO.getCaseId(),
                metaDTO.getRunLogId(), finalResult);
        runLogDetailService.saveContentToOss(runLogDetail,actionRunLogContentArrayList);
    }
    public void saveResultOld(ExecuteMetaDTO metaDTO) {
        CaseActionHandleResultFlag finalResult = this.getResult();
        //不存在前置动作，无需保存该执行步骤的数据
        if (!finalResult.isHasAction()) {
            return;
        }
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(metaDTO.getRunLogId());
        runStep.setType(RunStepEnum.PRE_ACTION.getCode());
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
        log.info("保存前置动作步骤信息,runLogId={}", metaDTO.getRunLogId());
        caseRunStepService.save(runStep);

        //2.保存run_log_detail，每个前置动作都需要保存一条记录
        if (CollectionUtils.isEmpty(finalResult.getActionHandleResultList())) {
            return;
        }
        //创建一个列表保存前置动作执行结果
        for (CaseActionHandleResult caseActionHandleResult : finalResult.getActionHandleResultList()) {
            Long preActionId = caseActionHandleResult.getActionId();
            CaseDataAction caseDataAction = caseDataActionService.getById(preActionId);
            ConfDatasource confDatasource = confDatasourceService.getById(caseDataAction.getDatasourceId());

            RunLogDetail runLogDetail = new RunLogDetail();
            runLogDetail.setRunLogId(metaDTO.getRunLogId());
            runLogDetail.setType(LogDetailTypeEnum.PRE_ACTION.getCode());
            runLogDetail.setRelationId(preActionId);
            runLogDetail.setRunStatus(caseActionHandleResult.isStatus() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());

            //组装前置动作执行详情content字段，实际为json格式
            ActionRunLogContent actionRunLogContent = new ActionRunLogContent();
            actionRunLogContent.setId(preActionId);
            actionRunLogContent.setName(caseDataAction.getName());
            actionRunLogContent.setEnv(metaDTO.getEnv());
            actionRunLogContent.setDatasourceId(caseDataAction.getDatasourceId());
            actionRunLogContent.setDatasourceName(confDatasource.getName());
            actionRunLogContent.setExecuteTime(caseDataAction.getExecuteTime());
            actionRunLogContent.setTriggerMode(caseDataAction.getTriggerMode());
            actionRunLogContent.setContent(caseDataAction.getContent());

            List<CaseActionBasicParam> inputParamResult = caseActionHandleResult.getInputParam();
            Map<String, CaseActionBasicParam> inputResultMap = CollectionUtils.isEmpty(inputParamResult) ?
                    new HashMap<>(): inputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));

            List<CaseActionBasicParam> outputParamResult = caseActionHandleResult.getOutputParam();
            Map<String, CaseActionBasicParam> outputResultMap = CollectionUtils.isEmpty(outputParamResult) ?
                    new HashMap<>() : outputParamResult.stream().collect(Collectors.toMap(CaseActionBasicParam::getParamName, Function.identity()));


            String inputParamStr = caseDataAction.getInputParam();
            String outputParamStr = caseDataAction.getOutputParam();
            if (StringUtils.isNotEmpty(inputParamStr)) {
                List<CaseActionParamDTO> inputParams = JSON.parseArray(inputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> inputParamWithActualValue = new ArrayList<>(inputParams.size());
                inputParams.forEach(caseActionParamDTO ->
                    inputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, inputResultMap.get(caseActionParamDTO.getParamName()).getActualValue())));
                actionRunLogContent.setInputParam(inputParamWithActualValue);
            }
            if (StringUtils.isNotEmpty(outputParamStr)) {
                List<CaseActionParamDTO> outputParams = JSON.parseArray(outputParamStr, CaseActionParamDTO.class);
                List<ActionParamDetail> outputParamWithActualValue = new ArrayList<>(outputParams.size());
                outputParams.forEach(caseActionParamDTO ->
                    outputParamWithActualValue.add(this.setParamDetail(caseActionParamDTO, outputResultMap.get(caseActionParamDTO.getParamName()).getActualValue())));
                actionRunLogContent.setOutputParam(outputParamWithActualValue);
            }
            runLogDetail.setContent(JSON.toJSONString(actionRunLogContent, SerializerFeature.DisableCircularReferenceDetect));
            log.info("保存前置动作执行详情, caseId={},runLogId={},actionId={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                    preActionId);
            //保存或更新
            Long oldRunLogDetailId = runLogDetailService.getIdByRunLogId(metaDTO.getRunLogId(),
                    LogDetailTypeEnum.PRE_ACTION, preActionId);

            if (oldRunLogDetailId == null) {
                runLogDetailService.saveContentToOss(runLogDetail);
            } else {
                log.info("执行,更新前置动作执行结果,caseId={},runLogId={},actionId={}", metaDTO.getCaseId(),
                        metaDTO.getRunLogId(), preActionId);
                runLogDetail.setId(oldRunLogDetailId);
                runLogDetailService.updateContentToOss(runLogDetail);
            }

        }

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
        handleFactory.register(RunStepEnum.PRE_ACTION, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.PRE_ACTION.getCode();
    }
}
