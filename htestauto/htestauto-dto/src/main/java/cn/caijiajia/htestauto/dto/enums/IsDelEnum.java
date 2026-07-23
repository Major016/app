package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @author chenjicnheng
 * @date 2025/4/6
 */
@Getter
public enum IsDelEnum {
    /**
     * 删除
     */
    IS_DEL(1, "删除"),
    /**
     * 无效/禁用
     */
    UN_DEL(0, "未删除"),
    ;

    IsDelEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private final Integer code;
    private final String name;

}
