package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 18:55
 **/
@Getter
public enum StepTypeEnum {

    KEYWORD(0,"引用关键字"),
    FUNCTION(1,"调用函数"),
    SELF(2,"自定义脚本"),
    ;

    /** 步骤表type */
    private Integer type;

    private String desc;


    StepTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    //获取KEYWORD和FUNCTION枚举
    public static StepTypeEnum getEnum(Integer type) {
        for (StepTypeEnum stepTypeEnum : StepTypeEnum.values()) {
            if (stepTypeEnum.getType().equals(type)) {
                return stepTypeEnum;
            }
        }
        return null;
    }

}
