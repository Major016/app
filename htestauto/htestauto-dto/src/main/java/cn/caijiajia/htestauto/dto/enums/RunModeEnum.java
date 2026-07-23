package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/11
 */
public enum RunModeEnum {
    /** 1-并行；2-串行 */
    CONCURRENT(1, "并行"),
    SERIAL(2, "串行"),
    ;


    RunModeEnum(Integer code, String name) {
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
