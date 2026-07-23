package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import cn.caijiajia.htestauto.dto.CaseDataAssertWithResultDTO;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.constant.RunConstant;
import cn.caijiajia.htestengine.domain.CaseDataAssert;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.ComputeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.*;

/**
 * @author chenxiao
 * @date 2024/3/20
 * 断言处理
 */
@Component
@Slf4j
public class AssertHandle extends AbstractHandle<ApiResponseWithRunInfo, List<AssertHandleResult>> implements InitializingBean {

    private static final String LOG_FORMAT = "传值计算失败,传值名: %s";

    @Override
    protected List<AssertHandleResult> doHandle(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO) throws Exception {
        //该用例的所有传值，无论是来源于请求参数、应答参数，都放在这一步。按照顺序计算传值、校验检查点，有一个失败即失败
        List<CaseDataAssert> passAndCheckList = metaDTO.getPassAndCheckList();
        if (CollectionUtils.isEmpty(passAndCheckList)) {
            log.info("用例ID={},env={},传值和检查点都为空", metaDTO.getCaseId(), metaDTO.getEnv());
            return Collections.emptyList();
        }
        List<AssertHandleResult> finalResult = new ArrayList<>();


        //请求参数的实际值，包括req_header
        String reqActualParam = redisUtils.getKeyValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseRespActualParam> reqActualParamList = JSON.parseArray(reqActualParam, ApiCaseRespActualParam.class);

        //应答参数的实际值，包括resp_header
        String respActualParam = redisUtils.getKeyValue(String.format(API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respActualParam, ApiCaseRespActualParam.class);

        //落用例执行记录详情表 run_log_detail
        RunLogDetail runLogDetail = new RunLogDetail();
        runLogDetail.setRunLogId(metaDTO.getRunLogId());
        runLogDetail.setType(LogDetailTypeEnum.ASSERT.getCode());

        //创建一个列表保存断言执行结果
        List<CaseDataAssertWithResultDTO> caseDataAssertWithResultDTOList=new ArrayList<>();

        for (CaseDataAssert passAndCheck : passAndCheckList) {

            AssertHandleResult assertHandleResult = new AssertHandleResult();
            assertHandleResult.setId(passAndCheck.getId());
            if (CaseAssertTypeEnum.PASS.getCode().equals(passAndCheck.getType())) {
                //为传值，计算传值
                CaseDataAssertWithResultDTO passResultDTO = new CaseDataAssertWithResultDTO();
                try {
                    passResultDTO = computePassValue(flowCaseId, caseId, metaDTO, passAndCheck, reqActualParamList, respActualParamList);
                    assertHandleResult.setResult(passResultDTO.getSuccess());
                    assertHandleResult.setActualValue(passResultDTO.getActualValue());
                    assertHandleResult.setType(passAndCheck.getType());
                    assertHandleResult.setName(passAndCheck.getName());
                    passResultDTO.setRunStatus(passResultDTO.getSuccess() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());
                    finalResult.add(assertHandleResult);
                    caseDataAssertWithResultDTOList.add(passResultDTO);

                } catch (Exception e) {
                    //出现问题就是失败
                    runLogDetail.setRunStatus(RunStatusEnum.FAILED.getCode());
                    log.warn("计算传值出错,caseId={},runLogId={},传值ID={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), passAndCheck.getId());
                    BeanUtils.copyProperties(passAndCheck, passResultDTO);
                    passResultDTO.setSuccess(Boolean.FALSE);
                    passResultDTO.setActualValue("传值计算出错:" + e.getMessage());
                    passResultDTO.setRunStatus(RunStatusEnum.FAILED.getCode());

                    assertHandleResult.setResult(Boolean.FALSE);
                    assertHandleResult.setActualValue("传值计算出错:" + e.getMessage());
                    assertHandleResult.setType(passAndCheck.getType());
                    assertHandleResult.setName(passAndCheck.getName());
                    finalResult.add(assertHandleResult);
                    caseDataAssertWithResultDTOList.add(passResultDTO);
                }
               /* this.savePassOrCheckLogDetail(passResultDTO, metaDTO.getRunLogId(), LogDetailTypeEnum.PASS_VALUE,
                        passAndCheck.getId(), passResultDTO.getSuccess());*/

                if (Boolean.FALSE.equals(passResultDTO.getSuccess())) {
                    log.info("传值计算失败,caseId={},runLogId={},传值名={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                            passAndCheck.getName());
                    break;
                }
            } else {

                //为明确是哪一个检查点出错，同时为保存检查点计算过程中出现的未知错误。此处catch exception处理
                CaseDataAssertWithResultDTO checkResultDTO = new CaseDataAssertWithResultDTO();
                try {
                    checkResultDTO = computeAndCheck(flowCaseId, caseId, metaDTO, passAndCheck, respActualParamList);
                    checkResultDTO.setRunStatus(checkResultDTO.getSuccess() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());
                    assertHandleResult.setResult(checkResultDTO.getSuccess());
                    assertHandleResult.setActualValue(checkResultDTO.getActualValue());
                    assertHandleResult.setExpectActualValue(checkResultDTO.getExpectActualValue());
                    assertHandleResult.setType(passAndCheck.getType());
                    assertHandleResult.setName(passAndCheck.getTitle());
                    finalResult.add(assertHandleResult);
                    caseDataAssertWithResultDTOList.add(checkResultDTO);
                } catch (Exception e) {
                    //出现问题就是失败
                    runLogDetail.setRunStatus(RunStatusEnum.FAILED.getCode());
                    log.warn(String.format("计算检查点出错,caseId=%s,runLogId=%s,检查点ID=%s", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                            passAndCheck.getId()), e);
                    BeanUtils.copyProperties(passAndCheck, checkResultDTO);
                    checkResultDTO.setSuccess(Boolean.FALSE);
                    checkResultDTO.setActualValue("检查点计算出错: " + e.getMessage());
                    checkResultDTO.setRunStatus(RunStatusEnum.FAILED.getCode());

                    assertHandleResult.setResult(Boolean.FALSE);
                    assertHandleResult.setActualValue("检查点计算出错: " + e.getMessage());
                    assertHandleResult.setExpectActualValue(checkResultDTO.getExpectActualValue());
                    assertHandleResult.setType(passAndCheck.getType());
                    assertHandleResult.setName(passAndCheck.getTitle());
                    finalResult.add(assertHandleResult);
                    caseDataAssertWithResultDTOList.add(checkResultDTO);
                }

                /*this.savePassOrCheckLogDetail(checkResultDTO, metaDTO.getRunLogId(), LogDetailTypeEnum.CHECK_VALUE,
                        passAndCheck.getId(), checkResultDTO.getSuccess());*/
                if (Boolean.FALSE.equals(checkResultDTO.getSuccess())) {
                    log.info("检查点失败,caseId={},runLogId={},检查点ID={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                            passAndCheck.getId());
                    break;
                }
            }
        }
        //保存一条runLogDetail
        runLogDetailService.saveContentToOss(runLogDetail,caseDataAssertWithResultDTOList);
        this.setResult(finalResult);
        return finalResult;
    }

    private void savePassOrCheckLogDetail(CaseDataAssertWithResultDTO passAndCheckResult, Long runLogId,
                                          LogDetailTypeEnum typeEnum, Long relationId, boolean success) {
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(runLogId);
        logDetail.setType(typeEnum.getCode());
        logDetail.setRelationId(relationId);
        logDetail.setRunStatus(success ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());
        logDetail.setContent(JSON.toJSONString(passAndCheckResult));

        Long oldDetailId = runLogDetailService.getIdByRunLogId(runLogId, typeEnum, relationId);
        if (oldDetailId == null) {
            runLogDetailService.saveContentToOss(logDetail);
        } else {
            logDetail.setId(oldDetailId);
            runLogDetailService.updateContentToOss(logDetail);
        }
    }

    /** 计算检查点并校验 */
    private CaseDataAssertWithResultDTO computeAndCheck(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO,
                                                        CaseDataAssert checkValue, List<ApiCaseRespActualParam> respActualParamList) throws Exception {
        CaseDataAssertWithResultDTO resultDTO = new CaseDataAssertWithResultDTO();
        BeanUtils.copyProperties(checkValue, resultDTO);
        String fromId = checkValue.getFromId();//参数key

        Object targetParamActualValue=null;

        //1、当fromId不为空时，respActualParamList（响应参数列表）为空，则报错，响应列表至少有一个httpcode，所以其实不会为null
        if(StringUtils.isNotBlank(fromId)&&CollectionUtils.isEmpty(respActualParamList)){
            log.error("取值失败,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), checkValue.getId(), checkValue.getTitle(), fromId);
            throw new HTestEngineException("取值失败，未匹配到对应" + checkValue.getTitle());
        }

        //2、在做一次校验，但是当fromId为空时，这段取值其实可以省略的
        //只要响应RespText不为空，则就会存在所有的响应定义，只是有paramKey，无actualValue
        if(CollectionUtils.isNotEmpty(respActualParamList)){

            // 日志记录开始取值
            log.info("开始取值,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), checkValue.getId(), checkValue.getTitle(), fromId);

            List<ApiCaseRespActualParam> targetParamActualValues = respActualParamList
                    .stream()
                    .filter(respActualParam -> respActualParam.getParamKey().equals(fromId))
                    .collect(Collectors.toList());

            //当fromId不为空时，根据ParamKey，找不到对应Param则报错
            //【注意】：当响应RespText为空时，respActualParamList就只有httpcode和resp_head，无body里的值，若断言boby里参数为[NULL],这里判断会报错

           /* if(StringUtils.isNotBlank(fromId)&&CollectionUtils.isEmpty(targetParamActualValues)){
                log.error("取值失败,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), checkValue.getId(), checkValue.getTitle(), fromId);
                throw new HTestEngineException("取值失败，未匹配到对应" + checkValue.getTitle());
            }*/

            //取到的值的ActualValue可以为null
            if(CollectionUtils.isNotEmpty(targetParamActualValues)){
               targetParamActualValue = targetParamActualValues.get(0).getActualValue();
            }
        }

        log.info("caseId={},runLogId={},检查点ID={},paramKey={},参数实际值={}", checkValue.getCaseId(),
                metaDTO.getRunLogId(), checkValue.getId(), fromId, targetParamActualValue);

        //预期值
        String expectLogicDetail = checkValue.getExpectLogicDetail();
        CaseAssertValueDetailDTO expect = JSON.parseObject(expectLogicDetail, CaseAssertValueDetailDTO.class);
        Object expectValue = null;

        //为复合型计算逻辑
        List<ApiCaseRespActualParam> inputActualParam = this.getInputActualParam();
        try{
            if (ValueTypeEnum.CONSTANT.getCode().equals(expect.getValueType())) {
                //预期值为常值，直接取value
                expectValue = expect.getValue();
                expectValue = BuildRequestHandle.NULL_SYMBOL.equals(expectValue) ? null : expectValue;
                expectValue = BuildRequestHandle.EMPTY_SYMBOL.equals(expectValue) ? "" : expectValue;

            } else {
                //预期值为自定义复合型
                log.info("caseId={},runLogId={},检查点ID={},预期值为自定义复合型,开始计算", checkValue.getCaseId(),
                        metaDTO.getRunLogId(), checkValue.getId());
                ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(JSON.toJSONString(expect.getValueDetail()), ValueDetailResultDTO.class);
                ValueDetailResultDTO detailResultDTO = paramParseComp.parse(flowCaseId, caseId, resultDTO.getEnv(), metaDTO.getRepText(), metaDTO.getRespText(),valueDetailResultDTO,inputActualParam);
                expectValue = detailResultDTO.getActualValue();
            }
        }catch (Exception e){
            throw new HTestEngineException(checkValue.getTitle()+"--检查点预期值计算异常："+e.getMessage());
        }

        log.info("caseId={},runLogId={},检查点ID={},预期值={}", checkValue.getCaseId(), metaDTO.getRunLogId(),
                checkValue.getId(), expectValue);

        if (expectValue != null) {
            resultDTO.setExpectActualValue(String.valueOf(expectValue));
        }

        //运算符
        try{
            String operatorLogicDetail = checkValue.getOperatorLogicDetail();
            CaseAssertValueDetailDTO operator = JSON.parseObject(operatorLogicDetail, CaseAssertValueDetailDTO.class);
            if (ValueTypeEnum.CONSTANT.getCode().equals(operator.getValueType())) {
                //运算符为内置，直接使用
                boolean checkResult = ComputeUtils.computeCaseCheck(targetParamActualValue, expectValue, operator.getValue());
                log.info("caseId={},runLogId={},检查点ID={},检查结果={}", checkValue.getCaseId(), metaDTO.getRunLogId(),
                        checkValue.getId(), checkResult);
                resultDTO.setActualValue(String.valueOf(targetParamActualValue));
                resultDTO.setSuccess(checkResult);
                return resultDTO;
            } else {
                //运算符为自定义复合型
                CaseAssertValueDetailDTO operatorLogic = JSON.parseObject(operatorLogicDetail, CaseAssertValueDetailDTO.class);
                ValueDetailResultDTO operatorDetail = JSON.parseObject(JSON.toJSONString(operatorLogic.getValueDetail()), ValueDetailResultDTO.class);
                ValueDetailResultDTO operatorDetailResult = paramParseComp.parse(flowCaseId, caseId, resultDTO.getEnv(), metaDTO.getRepText(), metaDTO.getRespText(),operatorDetail,inputActualParam);
                Object operateActualValue = operatorDetailResult.getActualValue();
                log.info("caseId={},runLogId={},检查点ID={},运算符计算结果={}", checkValue.getCaseId(), metaDTO.getRunLogId(),
                        checkValue.getId(), operateActualValue);
                if (operateActualValue != null) {
                    resultDTO.setActualValue(String.valueOf(operateActualValue));
                }
                boolean checkResult = ComputeUtils.computeCaseCheck(operateActualValue, expectValue, "等于");
                log.info("caseId={},runLogId={},检查点ID={},检查结果={}", checkValue.getCaseId(), metaDTO.getRunLogId(),
                        checkValue.getId(), checkResult);
                resultDTO.setSuccess(checkResult);
            }
        }catch (Exception e){

//            resultDTO.setFailedReason("检查点实际值与预期值比较异常," + e.getMessage());
            throw new HTestEngineException("检查点实际值与预期值比较异常," + e.getMessage());
        }

        return resultDTO;
    }

    /** 计算传值。根据actualValue是否为空，判断计算是否成功 */
    private CaseDataAssertWithResultDTO computePassValue(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO,
                                                         CaseDataAssert passValue, List<ApiCaseRespActualParam> reqActualParamList,
                                                         List<ApiCaseRespActualParam> respActualParamList) {
        CaseDataAssertWithResultDTO resultDTO = new CaseDataAssertWithResultDTO();
        BeanUtils.copyProperties(passValue, resultDTO);

        String operatorLogicDetail = passValue.getOperatorLogicDetail();
        CaseAssertValueDetailDTO passValueDetail  = JSON.parseObject(operatorLogicDetail, CaseAssertValueDetailDTO.class);
        Integer fromType = passValue.getFromType();
        List<ApiCaseRespActualParam> targetActualParamList = respActualParamList;

        //步骤传值需要从请求参数的实际值中获取
        if (PassValueFromTypeEnum.reqTypes().contains(fromType)|| PassValueFromTypeEnum.stepParamTypes().contains(fromType)) {
            targetActualParamList = reqActualParamList;
        }
        if (ValueTypeEnum.CONSTANT.getCode().equals(passValueDetail.getValueType())) {
            //没有其他计算逻辑，直接传值
            String paramKey = passValue.getFromId();
            List<ApiCaseRespActualParam> targetRespParam = targetActualParamList.stream()
                    .filter(respActualParam -> {
                        //respActualParam.getParamKey().equals(paramKey)
                        String key = respActualParam.getParamSeq() == null ? respActualParam.getParamKey() : respActualParam.getParamKey() + "_" + respActualParam.getParamSeq();
                        return paramKey.equals(key);
                    }).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(targetRespParam)) {
                log.error("传值计算,未在实际值中找到目标参数key,caseId={},runLogId={},传值ID={},传值名={},paramKey={}",
                        metaDTO.getCaseId(), metaDTO.getRunLogId(), passValue.getId(), passValue.getName(), paramKey);
                resultDTO.setActualValue(null);
                resultDTO.setSuccess(false);
//                throw new HTestEngineException(String.format(LOG_FORMAT, passValue.getName()));
                throw new HTestEngineException(String.format("未在实际值中找到目标参数，传值名: %s", passValue.getName()));
            } else {
                Object paramActualValue = targetRespParam.get(0).getActualValue();
                log.info("传值计算,caseId={},runLogId={},传值ID={},传值名={},计算出的实际值={}", metaDTO.getCaseId(),
                        metaDTO.getRunLogId(), passValue.getId(), passValue.getName(), paramActualValue);
                if (paramActualValue != null) {
                    redisUtils.setCaseParamValue(String.format(RunConstant.CASE_PASS_REDIS_KEY_FORMAT, flowCaseId, passValue.getName()),
                            String.valueOf(paramActualValue));
                    resultDTO.setActualValue(String.valueOf(paramActualValue));
                    resultDTO.setSuccess(true);
                    return resultDTO;
                }
                resultDTO.setActualValue(null);
                resultDTO.setSuccess(false);
                throw new HTestEngineException(String.format(LOG_FORMAT, passValue.getName()));
            }
        } else {
            //为复合型计算逻辑
            List<ApiCaseRespActualParam> inputActualParam = this.getInputActualParam();

            ValueDetailDTO valueDetailDTO = passValueDetail.getValueDetail();
            ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(JSON.toJSONString(valueDetailDTO), ValueDetailResultDTO.class);
            ValueDetailResultDTO result = paramParseComp.parse(flowCaseId, caseId,resultDTO.getEnv(), metaDTO.getRepText(), metaDTO.getRespText(),valueDetailResultDTO,inputActualParam);
            Object actualValue = result.getActualValue();
            log.info("应答参数传值计算,caseId={},runLogId={},传值ID={},传值名={},计算出的实际值={}", metaDTO.getCaseId(),
                    metaDTO.getRunLogId(), passValue.getId(), passValue.getName(), actualValue);
            if (actualValue != null) {
                redisUtils.setCaseParamValue(String.format(RunConstant.CASE_PASS_REDIS_KEY_FORMAT, flowCaseId, passValue.getName()),
                        String.valueOf(actualValue));
                resultDTO.setActualValue(String.valueOf(actualValue));
                resultDTO.setSuccess(true);
                return resultDTO;
            }
            resultDTO.setSuccess(false);
            resultDTO.setActualValue(null);
            throw new HTestEngineException(String.format("复合型传值计算失败，传值名: %s", passValue.getName()));
        }
    }

    @Override
    protected void saveResult(ApiResponseWithRunInfo responseWithRunInfo) {
        List<AssertHandleResult> handleResultList = this.getResult();
        if (CollectionUtils.isEmpty(handleResultList)) {
            return;
        }
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(responseWithRunInfo.getRunLogId());
        runStep.setType(RunStepEnum.HANDLE_ASSERT.getCode());
        Long[] runTime = this.getRunTime();
        runStep.setRunStart(runTime[0]);
        runStep.setRunEnd(runTime[1]);
        runStep.setRunDuration(runTime[1] - runTime[0]);
        runStep.setRunStatus(RunStatusEnum.SUCCESS.getCode());
        runStep.setRunResult(SUCCESS_CN);

        List<AssertHandleResult> failedAssertList = handleResultList.stream()
                .filter(assertHandleResult1 -> !assertHandleResult1.getResult())
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(failedAssertList)) {
            AssertHandleResult target = failedAssertList.get(0);
            String typeName = CaseAssertTypeEnum.PASS.getCode().equals(target.getType()) ?
                    CaseAssertTypeEnum.PASS.getName() : CaseAssertTypeEnum.CHECK.getName();
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(String.format("%s:【%s】,断言失败", typeName, target.getName()));
        }

        if (this.getException() != null) {
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getException().getMessage());
        }
        log.info("保存断言处理步骤信息, caseId={}, runLogId={}", responseWithRunInfo.getCaseId(), responseWithRunInfo.getRunLogId());
        caseRunStepService.save(runStep);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.HANDLE_ASSERT, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.HANDLE_ASSERT.getCode();
    }

    /**
     * 处理断言逻辑。 先放置
     * 对传入的用例ID、流程用例ID和元数据DTO进行断言处理，返回断言处理结果列表。
     * 如果传入的检查点列表为空，则直接返回空列表。
     * 否则，从Redis中获取请求和响应的实际参数值，遍历检查点列表，对每个检查点进行断言计算，
     * 并将结果添加到最终结果列表中。如果计算过程中出现异常，将记录异常信息并标记为失败。
     * 最后，保存运行日志详情和断言结果到OSS，并返回最终结果列表。
     *
     * @param flowCaseId 流程用例ID
     * @param caseId 用例ID
     * @param metaDTO 元数据DTO，包含运行日志ID、环境信息和检查点列表
     * @return 断言处理结果列表
     * @throws Exception 如果处理过程中出现异常
     */

    protected List<AssertHandleResult> doHandle01(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO) throws Exception {
        // 如果检查点列表为空，则直接返回空列表
        if (CollectionUtils.isEmpty(metaDTO.getPassAndCheckList())) {
            log.info("用例ID={},env={},传值和检查点都为空", metaDTO.getCaseId(), metaDTO.getEnv());
            return Collections.emptyList();
        }

        List<AssertHandleResult> finalResult = new ArrayList<>();
        List<CaseDataAssertWithResultDTO> caseDataAssertWithResultDTOList = new ArrayList<>();

        // 从Redis中获取请求参数的实际值列表
        String reqActualParam = redisUtils.getKeyValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseRespActualParam> reqActualParamList = JSON.parseArray(reqActualParam, ApiCaseRespActualParam.class);

        // 从Redis中获取响应参数的实际值列表
        String respActualParam = redisUtils.getKeyValue(String.format(API_RESP_FORMAT_REDIS_KEY_FORMAT, caseId));
        List<ApiCaseRespActualParam> respActualParamList = JSON.parseArray(respActualParam, ApiCaseRespActualParam.class);

        // 构造用例执行详情
        RunLogDetail runLogDetail = new RunLogDetail();
        runLogDetail.setRunLogId(metaDTO.getRunLogId());
        runLogDetail.setType(LogDetailTypeEnum.ASSERT.getCode());

        // 遍历断言列表并处理
        for (CaseDataAssert passAndCheck : metaDTO.getPassAndCheckList()) {
            AssertHandleResult assertHandleResult = new AssertHandleResult();
            assertHandleResult.setId(passAndCheck.getId());

            CaseDataAssertWithResultDTO resultDTO = new CaseDataAssertWithResultDTO();
            try {
                // 执行断言计算，更新结果DTO
                resultDTO = assertComputing(flowCaseId, caseId, metaDTO, passAndCheck, reqActualParamList, respActualParamList);
                resultDTO.setRunStatus(resultDTO.getSuccess() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());

                // 更新断言处理结果对象，并添加到最终结果列表
                assertHandleResult.setResult(resultDTO.getSuccess());
                assertHandleResult.setFailedReason(resultDTO.getFailedReason());
                assertHandleResult.setActualValue(resultDTO.getActualValue());
                assertHandleResult.setExpectActualValue(resultDTO.getExpectActualValue());
                assertHandleResult.setType(passAndCheck.getType());
                assertHandleResult.setName(passAndCheck.getName());

                finalResult.add(assertHandleResult);
                caseDataAssertWithResultDTOList.add(resultDTO);

            } catch (Exception e) {
                // 记录异常信息，更新运行状态为失败
                runLogDetail.setRunStatus(RunStatusEnum.FAILED.getCode());
                log.error("断言处理异常,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), passAndCheck.getId(), passAndCheck.getTitle(), e);

                // 处理异常情况，更新结果DTO为失败状态
                BeanUtils.copyProperties(passAndCheck, resultDTO);
                resultDTO.setSuccess(Boolean.FALSE);
                resultDTO.setFailedReason("断言处理异常," + e.getMessage());
                resultDTO.setActualValue(null);
                resultDTO.setExpectActualValue(null);
                resultDTO.setRunStatus(RunStatusEnum.FAILED.getCode());

                assertHandleResult.setResult(Boolean.FALSE);
                assertHandleResult.setFailedReason("断言处理异常," + e.getMessage());
                assertHandleResult.setActualValue(null);
                assertHandleResult.setExpectActualValue(null);
                assertHandleResult.setType(passAndCheck.getType());
                assertHandleResult.setName(passAndCheck.getName());

                finalResult.add(assertHandleResult);
                caseDataAssertWithResultDTOList.add(resultDTO);
            }
            if (Boolean.FALSE.equals(resultDTO.getSuccess())) {
                log.info("断言处理失败,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), passAndCheck.getId(), passAndCheck.getTitle());
                break;
            }
        }
        // 保存运行日志详情和断言结果到OSS
        runLogDetailService.saveContentToOss(runLogDetail, caseDataAssertWithResultDTOList);
        // 设置最终结果列表
        this.setResult(finalResult);
        return finalResult;
    }


    /**
     * 根据断言条件，进行参数计算或值传递，并返回断言结果。
     * @param flowCaseId 流程案例ID
     * @param caseId 案例ID
     * @param metaDTO 元数据DTO，包含案例ID和运行日志ID等信息
     * @param assertRow 断言行数据，包含断言的详细信息
     * @param reqActualParamList 请求实际参数列表
     * @param respActualParamList 响应实际参数列表
     * @return 断言结果DTO，包含断言是否成功及失败原因等信息
     * @throws Exception 如果断言过程中出现异常
     */
    private CaseDataAssertWithResultDTO assertComputing(Long flowCaseId, Long caseId, ApiResponseWithRunInfo metaDTO, CaseDataAssert assertRow,
                                                        List<ApiCaseRespActualParam> reqActualParamList, List<ApiCaseRespActualParam> respActualParamList) throws Exception {
        // 初始化断言结果DTO，并复制断言行数据到结果DTO中
        CaseDataAssertWithResultDTO resultDTO = new CaseDataAssertWithResultDTO();
        BeanUtils.copyProperties(assertRow, resultDTO);

        // 获取断言类型，并根据类型确定断言名称
        Integer assertType = assertRow.getType();
        String assertName = CaseAssertTypeEnum.PASS.getCode().equals(assertType) ? "传值" : "检查点";

        // 获取断言数据来源ID
        String fromId = assertRow.getFromId();
        Object paramActualValue = null;

        // 根据来源ID是否为空，进行不同的处理逻辑
        if (fromId != null && !fromId.isEmpty()){
            // 来源ID不为空时，处理请求或应答参数断言

            // 获取来源类型，并根据来源类型确定参数列表
            Integer fromType = assertRow.getFromType();
            String fromName = "应答参数";
            List<ApiCaseRespActualParam> targetActualParamList = respActualParamList;
            if (PassValueFromTypeEnum.reqTypes().contains(fromType)) {
                targetActualParamList = reqActualParamList;
                fromName = "请求参数";
            }

            // 根据来源类型的具体值，进一步确定来源名称
            for (PassValueFromTypeEnum example : PassValueFromTypeEnum.values()) {
                if (fromType.equals(example.getCode())) {
                    fromName = example.getName();
                    break;
                }
            }

            // 尝试根据来源ID从参数列表中获取实际值
            try {
                // 日志记录开始取值
                log.info(fromName + assertName + "开始取值,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), fromId);

                // 根据来源ID过滤参数列表，获取匹配的参数实际值
                List<ApiCaseRespActualParam> targetRespParam = targetActualParamList.stream()
                        .filter(respActualParam -> {
                            String key = respActualParam.getParamSeq() == null ? respActualParam.getParamKey() : respActualParam.getParamKey() + "_" + respActualParam.getParamSeq();
                            return fromId.equals(key);
                        }).collect(Collectors.toList());

                // 如果没有匹配到参数，记录错误并抛出异常
                if (CollectionUtils.isEmpty(targetRespParam)) {
                    log.error(fromName + assertName +"取值失败,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), fromId);
                    resultDTO.setActualValue(null);
                    resultDTO.setExpectActualValue(null);
                    resultDTO.setSuccess(false);
                    resultDTO.setFailedReason(fromName + assertName +"取值失败，未匹配到对应" + fromName);
                    throw new HTestEngineException(fromName + assertName +"取值失败，未匹配到对应" + fromName);
                }

                // 获取第一个匹配参数的实际值
                paramActualValue = targetRespParam.get(0).getActualValue();
            } catch (Exception e) {
                // 取值过程中发生异常，记录错误并抛出异常
                log.error(fromName + assertName +"取值异常,caseId={},runLogId={},id={},title={},fromId={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), fromId, e);
                resultDTO.setActualValue(null);
                resultDTO.setExpectActualValue(null);
                resultDTO.setSuccess(false);
                resultDTO.setFailedReason(fromName + assertName +"取值异常," + e);
                throw new HTestEngineException(fromName + assertName +"取值异常," + e);
            }
        } else {
            // 来源ID为空时，处理自定义断言逻辑

            // 尝试根据加工逻辑获取实际值
            try {
                String operatorLogicDetail = assertRow.getOperatorLogicDetail();
                CaseAssertValueDetailDTO operatorLogic = JSON.parseObject(operatorLogicDetail, CaseAssertValueDetailDTO.class);
                if (ValueTypeEnum.COMPLEX.getCode().equals(operatorLogic.getValueType())) {
                    // 复合型加工逻辑，需要计算
                    log.info("自定义"+ assertName +"开始加工,caseId={},runLogId={},id={},title={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle());
                    ValueDetailResultDTO operatorDetail = JSON.parseObject(JSON.toJSONString(operatorLogic.getValueDetail()), ValueDetailResultDTO.class);
                    ValueDetailResultDTO operatorDetailResult = paramParseComp.parse(flowCaseId, caseId, operatorDetail);
                    paramActualValue = operatorDetailResult.getActualValue();
                }
            } catch (Exception e) {
                // 加工逻辑处理发生异常，记录错误并抛出异常
                log.error("自定义"+ assertName + "加工异常,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), e);
                resultDTO.setActualValue(null);
                resultDTO.setExpectActualValue(null);
                resultDTO.setSuccess(false);
                resultDTO.setFailedReason("自定义"+ assertName + "加工异常," + e);
                throw new HTestEngineException("自定义"+ assertName + "加工异常," + e);
            }
        }

        // 设置实际值到断言结果DTO中
        resultDTO.setActualValue(String.valueOf(paramActualValue));

        // 根据断言类型，进行不同的处理逻辑：传值或检查点
        if(CaseAssertTypeEnum.PASS.getCode().equals(assertType)){
            // 处理传值逻辑

            // 尝试将值写入Redis缓存
            try {
                log.info("传值开始写Redis,caseId={},runLogId={},id={},title={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle());
                redisUtils.setCaseParamValue(String.format(RunConstant.CASE_PASS_REDIS_KEY_FORMAT, flowCaseId, assertRow.getName()),String.valueOf(paramActualValue));
            } catch (Exception e) {
                // 写入Redis缓存发生异常，记录错误并抛出异常
                log.error("传值写Redis异常,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), e);
                resultDTO.setExpectActualValue(null);
                resultDTO.setSuccess(false);
                resultDTO.setFailedReason("传值写Redis异常," + e);
                throw new HTestEngineException("传值写Redis异常," + e);
            }

            // 设置成功标志
            resultDTO.setSuccess(true);
            return resultDTO;
        } else {
            // 处理检查点逻辑

            // 获取预期值
            Object expectActualValue = null;
            try {
                String expectLogicDetail = assertRow.getExpectLogicDetail();
                CaseAssertValueDetailDTO expect = JSON.parseObject(expectLogicDetail, CaseAssertValueDetailDTO.class);
                if (ValueTypeEnum.CONSTANT.getCode().equals(expect.getValueType())) {
                    // 预期值为常量，直接获取值
                    log.info("检查点预期值开始获取,caseId={},runLogId={},id={},title={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle());
                    expectActualValue = expect.getValue();
                } else {
                    // 预期值为复合型，需要计算
                    log.info("检查点预期值开始计算,caseId={},runLogId={},id={},title={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle());
                    ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(JSON.toJSONString(expect.getValueDetail()), ValueDetailResultDTO.class);
                    ValueDetailResultDTO detailResultDTO = paramParseComp.parse(flowCaseId, caseId, valueDetailResultDTO);
                    expectActualValue = detailResultDTO.getActualValue();
                }

                // 设置预期值到断言结果DTO中
                resultDTO.setExpectActualValue(String.valueOf(expectActualValue));
            } catch (Exception e) {
                // 计算预期值发生异常，记录错误并抛出异常
                log.error("检查点预期值计算异常,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), e);
                resultDTO.setExpectActualValue(null);
                resultDTO.setSuccess(false);
                resultDTO.setFailedReason("检查点预期值计算异常," + e);
                throw new HTestEngineException("检查点预期值计算异常," + e);
            }

            // 比较实际值和预期值
            try {
                log.info("检查点实际值与预期值开始比较,caseId={},runLogId={},id={},title={}",metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle());
//                String operator = assertRow.getOperator();
                String operator = null;
                boolean checkResult = ComputeUtils.computeCaseCheck(paramActualValue, expectActualValue, operator);
                resultDTO.setSuccess(checkResult);
            } catch (Exception e) {
                // 比较实际值和预期值发生异常，记录错误并抛出异常
                log.error("检查点实际值与预期值比较异常,caseId={},runLogId={},id={},title={}", metaDTO.getCaseId(), metaDTO.getRunLogId(), assertRow.getId(), assertRow.getTitle(), e);
                resultDTO.setSuccess(false);
                resultDTO.setFailedReason("检查点实际值与预期值比较异常," + e);
                throw new HTestEngineException("检查点实际值与预期值比较异常," + e);
            }

            // 返回断言结果DTO
            return resultDTO;
        }
    }
}
