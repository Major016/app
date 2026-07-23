package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
public enum FlowCaseRunModeEnum {

    /**选中的流程用例执行方式
     *1-重新执行;
     *2-从上次失败或未执行处开始
     * */
    RE_RUN(1, "重新执行"),
    CONTINUE_RUN(2, "从上次失败或未执行处开始"),
    ;

    FlowCaseRunModeEnum(Integer code, String name) {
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
