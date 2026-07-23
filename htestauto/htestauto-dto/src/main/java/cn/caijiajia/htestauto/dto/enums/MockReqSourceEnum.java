package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author chenjincheng
 * @Description
 * @Date 2025/6/20 18:55
 **/
@Getter
public enum MockReqSourceEnum {

    FEIGN("Feign","通过feignStart调用"),
    GATEWAY("GateWay","通过HTestMock直接调用"),
    ;

    /** 步骤表type */
    private final String type;

    private final String desc;


    MockReqSourceEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static MockReqSourceEnum getEnum(String type) {
        for (MockReqSourceEnum stepTypeEnum : MockReqSourceEnum.values()) {
            if (stepTypeEnum.getType().equals(type)) {
                return stepTypeEnum;
            }
        }
        return null;
    }

}
