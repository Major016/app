package cn.caijiajia.htestauto.enums;


/**
 * @author chenxiao
 * @date 2024/3/12
 * task_case中用例来源
 */
public enum TaskCaseSourceEnum {
    NEW(1, "新增"),
    REUSE(2, "复用"),
    ;

    TaskCaseSourceEnum(Integer code, String name) {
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
