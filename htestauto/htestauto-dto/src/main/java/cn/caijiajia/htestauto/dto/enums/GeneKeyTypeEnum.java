package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 10:38
 **/
@Getter
public enum GeneKeyTypeEnum {
    ENTITY("TEMP_"),
    SECTION("SEC_"),
    STEP("STEP_"),
    KEYWORD("KEY_"),
    FIELD("FIELD_"),
    SELF("SELF_"),
    ;

    private String prefix;

    GeneKeyTypeEnum(String prefix) {
        this.prefix = prefix;
    }

}
