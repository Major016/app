package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/28
 * 后置动作执行时机
 */
public enum PostActionTriggerEnum {

    ALWAYS(1, "总是执行"),
    ON_SUCCESS(2, "成功时执行"),
    ON_FAIL(3, "失败时执行"),
    ;

    private Integer code;
    private String name;

    PostActionTriggerEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        PostActionTriggerEnum[] values = PostActionTriggerEnum.values();
        for (PostActionTriggerEnum triggerEnum : values) {
            if (triggerEnum.getCode().equals(code)) {
                return triggerEnum.getName();
            }
        }
        return ALWAYS.getName();
    }
}
