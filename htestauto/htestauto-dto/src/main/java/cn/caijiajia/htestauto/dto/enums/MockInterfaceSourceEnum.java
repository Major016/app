package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @author chenjicnheng
 * @date 2025/4/6
 */
@Getter
public enum MockInterfaceSourceEnum {
    /**
     * 自定义
     */
    AUTO(1, "自定义"),
    /**
     * API平台
     */
    API_CENTER(0, "API平台"),
    ;

    MockInterfaceSourceEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private final Integer code;
    private final String name;

}
