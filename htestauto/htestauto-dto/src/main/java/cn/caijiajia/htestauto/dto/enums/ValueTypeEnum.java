package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/5
 * 用例数据的类型
 */
public enum ValueTypeEnum {

    CONSTANT(1, "常值"),
    COMPLEX(2, "复合型"),
    DB(3, "数据类用例"),
    ;

    ValueTypeEnum(Integer code, String name) {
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
