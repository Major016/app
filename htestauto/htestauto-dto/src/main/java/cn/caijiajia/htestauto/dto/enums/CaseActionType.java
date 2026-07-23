package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
public enum CaseActionType {

    PRE_ACTION(1, "前置动作"),
    POST_ACTION(2, "后置动作"),
    ;

    private Integer code;
    private String name;

    CaseActionType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
