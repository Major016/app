package cn.caijiajia.htestauto.enums;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author chenxiao
 * @date 2024/3/22
 */
public enum TaskTypeEnum {

    REGRESSION_MANUAL(-9, "REGRESSION_MANUAL", "回归测试-手动触发"),
    REGRESSION_CICD(-8, "REGRESSION_CICD", "回归测试-CICD"),
    REGRESSION_TIMED(-7, "REGRESSION_TIMED", "回归测试-定时任务"),
    AUTOMATED(-6, "AUTOMATED", "自动化测试"),
    REGRESSION_CHANGED(-10, "REGRESSION_CHANGED", "回归测试-接口变更任务"),
    ;

    private Integer code;

    private String name;

    private String description;

    TaskTypeEnum(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static List<String> getAutoTask() {
        List<String> result = new ArrayList<>(4);
        result.add(REGRESSION_TIMED.getName());
        result.add(REGRESSION_CICD.getName());
        result.add(REGRESSION_MANUAL.getName());
        result.add(AUTOMATED.getName());
        result.add(REGRESSION_CHANGED.getName());
        return result;
    }

    /**
     * 获取过滤了包含执行集的任务类型
     */
    public static Set<String> getTaskFilterSet(){
        Set<String> result = new HashSet();
        result.add(AUTOMATED.getName());
        result.add(REGRESSION_CHANGED.getName());

        return result;
    }

    public static String getDescriptionByName(String name) {
        for (TaskTypeEnum taskTypeEnum : TaskTypeEnum.values()) {
            if (taskTypeEnum.getName().equals(name)) {
                return taskTypeEnum.getDescription();
            }
        }
        return null;
    }
}
