package cn.caijiajia.htestconfig.common.enums;

import lombok.Getter;

/**
 * @author chenjincheng
 * @date 2025/9/10
 */
@Getter
public enum RulePriorityEnum {

    P0(0, "P0"),
    P1(1, "P1"),
    P2(2, "P2"),
    ;

    private final Integer code;

    private final String description;

    RulePriorityEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }


    public String getDescription() {
        return description;
    }

    public static Integer getPriorityByDescription(String description) {
        for (RulePriorityEnum rulePriorityEnum : RulePriorityEnum.values()) {
            if (rulePriorityEnum.getDescription().equals(description)) {
                return rulePriorityEnum.getCode();
            }
        }
        return null;
    }
}
