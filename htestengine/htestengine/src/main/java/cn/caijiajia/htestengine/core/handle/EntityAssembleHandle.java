package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.domain.ConfKeyword;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.domain.TestEntity;
import cn.caijiajia.htestengine.dto.BuildEntityParamDTO;
import cn.caijiajia.htestengine.dto.TmplCodeInfo;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.ConfKeywordService;
import cn.caijiajia.htestengine.utils.MyStringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/28 18:13
 */

@Component
@Slf4j
public class EntityAssembleHandle extends AbstractHandle<BuildEntityParamDTO, TmplCodeInfo> implements InitializingBean {

    @Resource
    private ConfKeywordService confKeywordService;

    @Override
    protected TmplCodeInfo doHandle(Long flowCaseId, Long caseId, BuildEntityParamDTO buildEntityParamDTO) throws Exception {
        // 1、根据testEntity中语言，以及引擎获取对应框架信息
        TestEntity testEntity = buildEntityParamDTO.getTestEntity();
        String scriptCode;
        if ("python".equals(testEntity.getScriptType()) && "playwright".equals(testEntity.getExecEngine())) {
            scriptCode = buildPlaywrightRunCode(flowCaseId, testEntity, buildEntityParamDTO);
        } else if ("python".equals(testEntity.getScriptType()) && "selenium".equals(testEntity.getExecEngine())) {
            scriptCode = buildSeleniumRunCode(flowCaseId, testEntity, buildEntityParamDTO);
        } else if ("python".equals(testEntity.getScriptType()) && "python".equals(testEntity.getExecEngine())) {
            scriptCode = buildPythonRunCode(flowCaseId, testEntity, buildEntityParamDTO);
        } else {
            // TODO DB自动化脚本
            throw new HTestEngineException("不支持的脚本类型");
        }
        // 2、获取模板带实际值的数据
        // 3、循环模板带实际值数据，替换框架中数据
        // 4、拼接为Python代码
        TmplCodeInfo result = new TmplCodeInfo();
        result.setEntityCodeDetail(scriptCode);
        // 保存到oss
        this.saveResultToOss(buildEntityParamDTO, LogDetailTypeEnum.TMPL_SCRIPT_INFO.getCode(), result);
        // 保存到执行步骤表
        this.setResult(result);
        return result;
    }

    private String buildPythonRunCode(Long flowCaseId, TestEntity testEntity, BuildEntityParamDTO buildEntityParamDTO) {
        // 查出片段及步骤框架-关键字
        ConfKeyword seleniumSectionStepKeyword = confKeywordService.getKeywordByCondition("python_section_step_build", 1, testEntity.getExecEngine());
        // 构造片段及步骤
        if (StringUtils.isNotEmpty(seleniumSectionStepKeyword.getCodeDetail())) {
            String sectionAndStepScript =  buildSectionAndStep(buildEntityParamDTO, seleniumSectionStepKeyword);
            // 构造主代码
            ConfKeyword seleniumMainKeyword = confKeywordService.getKeywordByCondition("python_main_build", 1, testEntity.getExecEngine());
            return buildMainScript(flowCaseId, buildEntityParamDTO, seleniumMainKeyword, sectionAndStepScript);
        } else {
            throw new HTestEngineException("python_section_step_build关键字代码为空");
        }
    }

    private String buildSeleniumRunCode(Long flowCaseId, TestEntity testEntity, BuildEntityParamDTO buildEntityParamDTO) {
        // 查出片段及步骤框架-关键字
        ConfKeyword seleniumSectionStepKeyword = confKeywordService.getKeywordByCondition("selenium_section_step_build", 1, testEntity.getExecEngine());
        // 构造片段及步骤
        if (StringUtils.isNotEmpty(seleniumSectionStepKeyword.getCodeDetail())) {
            String sectionAndStepScript =  buildSectionAndStep(buildEntityParamDTO, seleniumSectionStepKeyword);
            // 构造主代码
            ConfKeyword seleniumMainKeyword = confKeywordService.getKeywordByCondition("selenium_main_build", 1, testEntity.getExecEngine());
            return buildMainScript(flowCaseId, buildEntityParamDTO, seleniumMainKeyword, sectionAndStepScript);
        } else {
            throw new HTestEngineException("selenium_section_step_build关键字代码为空");
        }
    }

    private String buildMainScript(Long flowCaseId,BuildEntityParamDTO buildEntityParamDTO, ConfKeyword seleniumMainKeyword, String sectionAndStepScript) {
        if (StringUtils.isNotEmpty(seleniumMainKeyword.getCodeDetail())) {
//            String mainCode = MyStringUtils.replaceMainScript(buildEntityParamDTO, seleniumMainKeyword.getCodeDetail(), sectionAndStepScript);

            Map<String, String> replaceMap = new HashMap<>(3);

            replaceMap.put("run_id", String.valueOf(buildEntityParamDTO.getRunLogId()));
            replaceMap.put("browser_mode", buildEntityParamDTO.getBrowserMode());
            // flowCaseId 流程用例的ID/单用例的ID
            replaceMap.put("case_id", String.valueOf(flowCaseId));
            String replacedScript = MyStringUtils.replacePlaceholders(seleniumMainKeyword.getCodeDetail(), replaceMap);
            String mainCode = MyStringUtils.replaceMainScript(buildEntityParamDTO, replacedScript, sectionAndStepScript);
            log.info("构造主代码完成, caseScript:{}", mainCode);
            return mainCode;

        } else {
            throw new HTestEngineException("selenium_main_build关键字代码为空");
        }
    }

    private String buildPlaywrightRunCode(Long flowCaseId, TestEntity testEntity, BuildEntityParamDTO buildEntityParamDTO) {
        // 查出片段及步骤框架-关键字
        ConfKeyword seleniumSectionStepKeyword = confKeywordService.getKeywordByCondition("playwright_section_step_build", 1, testEntity.getExecEngine());
        // 构造片段及步骤
        if (StringUtils.isNotEmpty(seleniumSectionStepKeyword.getCodeDetail())) {
            String sectionAndStepScript =  buildSectionAndStep(buildEntityParamDTO, seleniumSectionStepKeyword);
            // 构造主代码
            ConfKeyword seleniumMainKeyword = confKeywordService.getKeywordByCondition("playwright_main_build", 1, testEntity.getExecEngine());
            return buildMainScript(flowCaseId, buildEntityParamDTO, seleniumMainKeyword, sectionAndStepScript);
        } else {
            throw new HTestEngineException("playwright_section_step_build关键字代码为空");
        }
    }


    /**
     * 构造片段及步骤
     *try:
     *     #${step_script}
     *     run_log("${run_id}", "${step_id}", "succ", "${step_name}.png", driver.get_screenshot_as_png())
     * except Exception as ee:
     *     run_log("${run_id}", "${step_id}", "fail", "${step_name}.png", driver.get_screenshot_as_png(), str(ee))
     *     return
     */
    private String buildSectionAndStep(BuildEntityParamDTO buildEntityParamDTO, ConfKeyword stepCode) {
        StringBuilder sb = new StringBuilder();

        TestEntityContentVO entityContent = buildEntityParamDTO.getEntityContent();
        log.info("开始构造步骤, {}", JSON.toJSONString(entityContent));
        if (entityContent.getTestSectionVOList() != null && CollectionUtils.isNotEmpty(entityContent.getTestSectionVOList())) {

            entityContent.getTestSectionVOList().forEach(section -> {
                // 启用的片段进行拼接
                if (section.getChildren() != null && CollectionUtils.isNotEmpty(section.getChildren()) && section.getStatus() == 1 && "ON".equals(section.getCaseStatus())) {
                    section.getChildren().forEach(step -> {
                        // 启用的步骤进行拼接
                        if (step.getStatus() == 1 && "ON".equals(step.getCaseStatus())) {
                            log.info("步骤开始替换框架中step_script数据, stepId:{}", step.getId());
                            ConfKeyword stepFrameCode = new ConfKeyword();
                            // 获取框架中try代码块
                            BeanUtils.copyProperties(stepCode, stepFrameCode);

                            Map<String, String> replaceMap = new HashMap<>(4);

                            replaceMap.put("run_id", String.valueOf(buildEntityParamDTO.getRunLogId()));
                            replaceMap.put("step_id", String.valueOf(step.getId()));
                            replaceMap.put("step_name", step.getName());
                            replaceMap.put("step_script", step.getCodeDetail());
                            replaceMap.put("keyword_name", step.getKeyword());

                            String replaceScript = MyStringUtils.replacePlaceholders(stepFrameCode.getCodeDetail(), replaceMap);

                            log.info("步骤替换框架中step_script数据完成, replaceScript:{}",replaceScript);
                            sb.append("\n").append(replaceScript).append("\n");
                        }
                    });
                }
            });
        }
        log.info("构造片段及步骤完成, 构造结果为:{}", sb);
        return sb.toString();
    }

    private void saveResultToOss(BuildEntityParamDTO metaDTO, Integer type, TmplCodeInfo tmplCodeInfo) {
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(metaDTO.getRunLogId());
        logDetail.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        logDetail.setType(type);
        logDetail.setContent(JSON.toJSONString(tmplCodeInfo, SerializerFeature.DisableCircularReferenceDetect));
        runLogDetailService.saveContentToOss(logDetail);
    }



    @Override
    protected void saveResult(BuildEntityParamDTO buildEntityParamDTO) {
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(buildEntityParamDTO.getRunLogId());
        runStep.setType(RunStepEnum.ENTITY_ASSEMBLE.getCode());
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
        log.info("保存模板用例组装信息,caseId={},runLogId={}", buildEntityParamDTO.getCaseId(), buildEntityParamDTO.getRunLogId());
        caseRunStepService.save(runStep);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.ENTITY_ASSEMBLE.getCode();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.ENTITY_ASSEMBLE, this);
    }
}
