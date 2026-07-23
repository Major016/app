package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @author chenxiao
 * @date 2024/3/1
 */
@Getter
public enum StatusEnum {
    /**
     * 有效/启用
     */
    VALID(1, "有效/启用"),
    /**
     * 无效/禁用
     */
    INVALID(0, "无效/禁用"),
    ;

    StatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private final Integer code;
    private final String name;

}
