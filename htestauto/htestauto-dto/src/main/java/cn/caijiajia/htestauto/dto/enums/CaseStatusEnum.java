package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
public enum CaseStatusEnum {

    /** 状态：0-初始化, 1-待维护, 2-已维护, 3-废弃 */
    INIT(0, "初始化"),
    NOT_READY(1, "待维护"),
    DONE(2, "已维护"),
    DISCARD(3, "废弃"),

    ;


    CaseStatusEnum(Integer code, String name) {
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
