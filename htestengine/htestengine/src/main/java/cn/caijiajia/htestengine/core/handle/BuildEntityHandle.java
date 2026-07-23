package cn.caijiajia.htestengine.core.handle;


import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.common.vo.web.StepFieldVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.dto.*;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import cn.caijiajia.htestengine.service.CaseDataService;
import cn.caijiajia.htestengine.service.HTestAutoService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.REQ_PARAM_REDIS_KEY_FORMAT;
import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/27 20:30
 */

@Component
@Slf4j
public class BuildEntityHandle extends AbstractHandle<ExecuteMetaDTO, TestEntityContentVO> implements InitializingBean {

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private HTestAutoService hTestAutoService;


    //定义非参数化列表（为全局变量，则后续需要做清除列表操作，否则每次用例执行列表获取到的都是多个用例的叠加）
    //private List<ApiCaseRespActualParam> nonparametricParamList = new ArrayList<>();

    @Override
    protected TestEntityContentVO doHandle(Long flowCaseId, Long caseId, ExecuteMetaDTO metaDTO) throws Exception {

        //定义非参数化列表
        List<ApiCaseRespActualParam> nonparametricParamList = new ArrayList<>();

        // 查出所有参数，step，section，stepField
        List<CaseDataDO> caseDataDOList = caseDataService.getCaseData(metaDTO.getCaseId(), metaDTO.getEnv());
        // 调用模板参数接口-展示所有片段及步骤，模板中步骤及片段启用信息，用例启用及禁用信息
        TestEntityContentVO entityContent = hTestAutoService.getTmplParams(metaDTO.getCaseId(), metaDTO.getEnv());

        List<StepFieldVO> stepFieldList = new ArrayList<>(caseDataDOList.size());
        findEnableSectionAndStep(entityContent, stepFieldList);
        // 找出已启用步骤下的参数数据ID
        List<String> stepFieldIds = stepFieldList.stream().map(StepFieldVO::getStepFieldId).map(Object::toString).collect(Collectors.toList());

        //1.计算每个参数的实际值
        List<ApiCaseRespActualParam> inputActualParamList = new ArrayList<>(32);
        for (CaseDataDO caseDataDO : caseDataDOList) {
            if (stepFieldIds.contains(caseDataDO.getParamKey())) {
                Object actualValue = null;
                // 1.1 WEB或者DB用例，片段或者步骤不需要获取实际值
                if (ValueTypeEnum.CONSTANT.getCode().equals(caseDataDO.getValueType())) {
                    actualValue = caseDataDO.getParamValue();
                } else if (ValueTypeEnum.COMPLEX.getCode().equals(caseDataDO.getValueType())) {
                    ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(caseDataDO.getValueDetail(), ValueDetailResultDTO.class);
                    if(valueDetailResultDTO != null){
                        valueDetailResultDTO.setEnv(metaDTO.getEnv());
                        //传入inputActualParamList，避免引用的请求参数值是复合类型，这样可以得到实际值
                        //传入caseDataDOList，避免引用的的请求参数，排在此参数之下；若排在之下，必须要为常值
                        ValueDetailResultDTO result = paramParseComp.parse(flowCaseId, caseId, valueDetailResultDTO,inputActualParamList,caseDataDOList);
                        actualValue = result.getActualValue();
                    }else {
                        actualValue=caseDataDO.getParamValue();
                    }
                } else {
                    log.info("片段或者步骤不需要获取实际值，paramKey为: {}", caseDataDO.getParamKey());
                }
                ApiCaseRespActualParam inputActualParam = new ApiCaseRespActualParam();
                inputActualParam.setCaseId(metaDTO.getCaseId());
                inputActualParam.setParamKey(caseDataDO.getParamKey());
                inputActualParam.setParamSeq(caseDataDO.getParamSeq());
                inputActualParam.setEnv(metaDTO.getEnv());
                inputActualParam.setActualValue(actualValue);
                inputActualParamList.add(inputActualParam);
            } else {
                log.info("未匹配到参数值，paramKey为: {}", caseDataDO.getParamKey());
            }
        }

        // TODO 执行入口信息
        // 2、设置模板参数中，参数化的实际值
        TestEntityContentVO result = buildTmplParamWithActualValue(metaDTO, inputActualParamList, entityContent,nonparametricParamList);
        // 保存到执行步骤表
        this.setResult(result);

        // 3.每个模板参数的实际值，保存到redis中
        log.info("执行WEB用例，模板参数实际值：{}", JSON.toJSONString(inputActualParamList, SerializerFeature.WriteMapNullValue));
        //将非参数化参数放在列表后，打印输出
        inputActualParamList.addAll(nonparametricParamList);
        log.info("执行WEB用例，模板参数实际值(含非参数化)：{}", JSON.toJSONString(inputActualParamList, SerializerFeature.WriteMapNullValue));
        redisUtils.setCaseParamValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId), JSON.toJSONString(inputActualParamList));
        //log.info("执行WEB用例，模板参数实际值：{}", JSON.toJSONString(inputActualParamList, SerializerFeature.WriteMapNullValue));
        //把实际值放在线程变量中
        this.setInputActualParam(inputActualParamList);

        return result;
    }

    private void findEnableSectionAndStep(TestEntityContentVO entityContent, List<StepFieldVO> stepFieldList) {
        if (CollectionUtils.isNotEmpty(entityContent.getTestSectionVOList())) {
            for (TestSectionContentVO sectionContent : entityContent.getTestSectionVOList()) {
                // 模板中片段启用，用例中片段启用
                if (sectionContent.getStatus() == 1 && "ON".equals(sectionContent.getCaseStatus())) {
                    if (CollectionUtils.isNotEmpty(sectionContent.getChildren())) {
                        for (SectionStepContentVO stepContent : sectionContent.getChildren()) {
                            // 模板中步骤启用, 用例中片段启用
                            if (stepContent.getStatus() == 1 && "ON".equals(stepContent.getCaseStatus())) {
                                if (CollectionUtils.isNotEmpty(stepContent.getStepFieldVOList())) {
                                    stepFieldList.addAll(stepContent.getStepFieldVOList());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private TestEntityContentVO buildTmplParamWithActualValue(ExecuteMetaDTO metaDTO, List<ApiCaseRespActualParam> inputActualParamList, TestEntityContentVO entityContent,List<ApiCaseRespActualParam> nonparametricParamList) {

//        if (CollectionUtils.isEmpty(inputActualParamList)) {
//            saveResultToOss(metaDTO, LogDetailTypeEnum.TMPL_PARAM_INFO.getCode(), entityContent);
//            return entityContent;
//        }

        Map<String, Object> actualValueMap = new HashMap<>(64);
        inputActualParamList.forEach(actualParam -> {
            if (actualParam.getActualValue() != null) {
                String key = actualParam.getParamSeq() == null ? actualParam.getParamKey() : actualParam.getParamKey() + "_" + actualParam.getParamSeq();
                actualValueMap.put(key, actualParam.getActualValue());
            }
        });
        for (TestSectionContentVO sectionContent : entityContent.getTestSectionVOList()) {
            setActualValue(sectionContent, actualValueMap,metaDTO,nonparametricParamList);
        }

        log.info("保存到OSS模板参数实际值,caseId={},runLogId={},模板参数实际值={}", metaDTO.getCaseId(), metaDTO.getRunLogId(),
                JSON.toJSONString(entityContent, SerializerFeature.WriteMapNullValue));
        saveResultToOss(metaDTO, LogDetailTypeEnum.TMPL_PARAM_INFO.getCode(), entityContent);
        return entityContent;
    }

    private void setActualValue(TestSectionContentVO sectionContent, Map<String, Object> actualValueMap,ExecuteMetaDTO metaDTO,List<ApiCaseRespActualParam> nonparametricParamList) {
        if (sectionContent.getChildren() != null && CollectionUtils.isNotEmpty(sectionContent.getChildren())) {
            // 遍历片段下步骤
            for (SectionStepContentVO stepContentVO : sectionContent.getChildren()) {

                String newCodeDetail = stepContentVO.getCodeDetail();

               if (stepContentVO.getStepFieldVOList() != null && CollectionUtils.isNotEmpty(stepContentVO.getStepFieldVOList())) {
                   // 遍历步骤下所有参数
                   for (StepFieldVO stepFieldVO : stepContentVO.getStepFieldVOList()) {
                       // 参数是参数化的
                       log.info("步骤获取实际值，步骤ID={}，参数StepFieldId={}", stepContentVO.getId(), stepFieldVO.getStepFieldId());
                       if (stepFieldVO.getParameterized() == 1) {
                           // stepFieldVO.getStepFieldId() == case_data表中paramKey
                           Object actualValue = actualValueMap.get(String.valueOf(stepFieldVO.getStepFieldId()));
                           log.info("参数={}, 实际值={}", stepFieldVO.getName(), actualValue);
                           if (actualValue != null) {
                               stepFieldVO.setActualValue(actualValue);
                               // 替换newCodeDetail中${element_name}的值为实际值
                               newCodeDetail = newCodeDetail.replace("${" + stepFieldVO.getName() + "}", String.valueOf(actualValue));
                           }
                       } else {
                           // 非参数化的，直接取Value值
                           log.info("参数={}, 实际值={}", stepFieldVO.getName(), stepFieldVO.getValue());
                           stepFieldVO.setActualValue(stepFieldVO.getValue());
                           newCodeDetail = newCodeDetail.replace("${" + stepFieldVO.getName() + "}", stepFieldVO.getValue());
                           //非参数化参数集合
                           ApiCaseRespActualParam inputActualParam = new ApiCaseRespActualParam();
                           inputActualParam.setCaseId(metaDTO.getCaseId());
                           inputActualParam.setParamKey(stepFieldVO.getStepFieldId().toString());
                           inputActualParam.setParamName(stepFieldVO.getName());
                           inputActualParam.setParamSeq(null);
                           inputActualParam.setEnv(metaDTO.getEnv());
                           inputActualParam.setActualValue(stepFieldVO.getValue());
                           nonparametricParamList.add(inputActualParam);
                       }
                   }
                   log.info("步骤获取实际值，步骤ID={}，newCodeDetail={}", stepContentVO.getId(), newCodeDetail);
                   stepContentVO.setCodeDetail(newCodeDetail);
               }
            }
        }
    }

    private void saveResultToOss(ExecuteMetaDTO metaDTO, Integer type, TestEntityContentVO entityContent) {
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(metaDTO.getRunLogId());
        logDetail.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        logDetail.setType(type);
        logDetail.setContent(JSON.toJSONString(entityContent, SerializerFeature.DisableCircularReferenceDetect));
        runLogDetailService.saveContentToOss(logDetail);
    }

    @Override
    protected void saveResult(ExecuteMetaDTO metaDTO) {
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(metaDTO.getRunLogId());
        runStep.setType(RunStepEnum.BUILD_ENTITY.getCode());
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
        log.info("保存模板用例编译步骤信息,caseId={},runLogId={}", metaDTO.getCaseId(), metaDTO.getRunLogId());
        caseRunStepService.save(runStep);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.BUILD_ENTITY, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.BUILD_ENTITY.getCode();
    }


}
