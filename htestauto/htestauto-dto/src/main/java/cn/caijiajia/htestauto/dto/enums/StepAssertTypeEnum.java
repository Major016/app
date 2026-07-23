package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/8 14:27
 **/
@Getter
public enum StepAssertTypeEnum {

    STEP_COMMON(0,"一般",PassValueFromTypeEnum.COMMON_STEP_PARAM),
    STEP_PASS(1, "传值", PassValueFromTypeEnum.PASS_STEP_PARAM),
    STEP_CHECK(2, "断言",PassValueFromTypeEnum.CHECK_STEP_PARAM)
    ;

    private Integer code;
    private String name;

    //对应Assert表fromType
    private PassValueFromTypeEnum passValueFromTypeEnum;

    StepAssertTypeEnum(Integer code, String name, PassValueFromTypeEnum passValueFromTypeEnum) {
        this.code = code;
        this.name = name;
        this.passValueFromTypeEnum = passValueFromTypeEnum;
    }

    public static PassValueFromTypeEnum getPassValueFromTypeEnum(Integer code) {

        StepAssertTypeEnum stepAssertTypeEnum = Stream.of(StepAssertTypeEnum.values())
                .filter(item -> item.getCode().equals(code))
                .findFirst()
                .orElse(null);

        return stepAssertTypeEnum==null?null:stepAssertTypeEnum.getPassValueFromTypeEnum();

    }

}
