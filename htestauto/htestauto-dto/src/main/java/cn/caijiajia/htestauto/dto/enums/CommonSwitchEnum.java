package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/31 14:15
 */
@Getter
public enum CommonSwitchEnum {

    YES(1, "开"),
    NO(0, "关");

    private Integer code;
    private String name;

    CommonSwitchEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

}
