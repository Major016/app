package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/27 11:00
 */

public enum CaseRunFailResultEnum {

    DEVELOP(0, "开发编码问题"),
    ENV(1, "环境问题"),

    ARTIFACT(2, "制品问题"),

    CASE(3, "用例需要更新")
    ;

    CaseRunFailResultEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    private Integer code;
    private String description;

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

}
