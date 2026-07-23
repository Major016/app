package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/9/9 15:45
 **/
@Getter
public enum AgentStatusEnum {
    OFFLINE(0, "离线"),
    FREE(1, "空闲"),
    BUSY(2,"忙碌");

    private Integer code;
    private String desc;
    AgentStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
