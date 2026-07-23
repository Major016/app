package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestengine.dto.BuildEntityParamDTO;
import io.swagger.models.auth.In;

import java.util.Map;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/29 15:52
 */
public class MyStringUtils {

    public static String replacePlaceholders(String script, Map<String, String> replacements) {
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            script = script.replace("${" + entry.getKey() + "}", entry.getValue());
            script = script.replace("#{" + entry.getKey() + "}", entry.getValue());
        }
        return script;
    }

    public static String replaceScript(Long runLogId, Long stepId, String stepName, String script, String stepFrameScript) {
        // 替换脚本中所有${runLogId}为runLogId
        if (stepFrameScript.contains("${run_id}")) {
            stepFrameScript = stepFrameScript.replace("${run_id}", String.valueOf(runLogId));
        }
        // 替换脚本中所有${stepId}为stepId
        if (stepFrameScript.contains("${step_id}")) {
            stepFrameScript = stepFrameScript.replace("${step_id}", String.valueOf(stepId));
        }
        if (stepFrameScript.contains("${step_name}")) {
            // 替换脚本中所有${stepName}为stepName
            stepFrameScript = stepFrameScript.replace("${step_name}", stepName);
        }
        if (stepFrameScript.contains("${step_script}")) {
            // script中代码每一行添加8个空格
            stepFrameScript = stepFrameScript.replace("${step_script}", script);
        }
        return stepFrameScript;
    }


    public static String replaceMainScript(BuildEntityParamDTO buildEntityParamDTO, String mainCode, String sectionAndStepScript) {
        // 替换脚本中所有${runLogId}为runLogId
        if (mainCode.contains("${run_id}")) {
            mainCode = mainCode.replace("${run_id}", String.valueOf(buildEntityParamDTO.getRunLogId()));
        }
//        if (mainCode.contains("${new_browser}")) {
//            mainCode = mainCode.replace("${new_browser}", String.valueOf(buildEntityParamDTO.getNewBrowser()));
//        }
        if (mainCode.contains("${browser_mode}")) {
            mainCode = mainCode.replace("${browser_mode}", buildEntityParamDTO.getBrowserMode());
        }
        if (mainCode.contains("${case_script}")) {
            sectionAndStepScript = sectionAndStepScript.replace("\n", "\n        ");
            mainCode = mainCode.replace("${case_script}",  sectionAndStepScript);
        }
        return mainCode;
    }
}
