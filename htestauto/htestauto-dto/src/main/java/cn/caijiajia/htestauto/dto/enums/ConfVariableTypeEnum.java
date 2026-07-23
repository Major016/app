package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/1
 */
public enum ConfVariableTypeEnum {
    //类型：0-字符型, 1-枚举型, 2-文件型

    STR(0, "字符型"),
    ENUM(1, "枚举型"),
    FILE(2, "文件型"),
    ;

    ConfVariableTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private Integer code;
    private String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
