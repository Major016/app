package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * 模板状态（NEW-新建、DESIGN-设计中、ONLINE-已发布、OFFLINE-已下线、ABANDONED-已废弃）
 * @Date 2024/8/20 14:27
 **/
@Getter
public enum EntityStatusEnum {

    NEW("新建"),
    DESIGN("设计中"),
    ONLINE("已发布"),
    OFFLINE("已下线"),
    ABANDONED("已废弃");

    private String desc;

    EntityStatusEnum(String desc) {
        this.desc = desc;
    }
}
