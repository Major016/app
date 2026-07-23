package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/6/6 9:57
 **/

@Getter
public enum SceneChangeActionEnum {

    ENABLE("启用场景"),
    DISABLE("禁用场景"),
    DEL("删除场景"),
    OWNER_CHANGE("场景负责人变更"),
    SOURCE_CHANGE("场景响应来源变更"),
    NOTICE_FLAG_ENABLE("MOCK变更通知开启"),
    NOTICE_FLAG_DISABLE("MOCK变更通知关闭"),
    RULE_CHANGE("策略规则变更"),
    RESP_CHANGE("响应参数变更"),
    ;

    private String desc;

    SceneChangeActionEnum(String desc) {
        this.desc = desc;
    }

    public static String getDescByName(String name) {
        for (SceneChangeActionEnum value : SceneChangeActionEnum.values()) {
            if (value.name().equals(name)) {
                return value.getDesc();
            }
        }
        return null;
    }

    public static Set<String> noticeFlagActionSet() {
        Set<String> set = new HashSet<>();
        set.add(SceneChangeActionEnum.NOTICE_FLAG_ENABLE.getDesc());
        set.add(SceneChangeActionEnum.NOTICE_FLAG_DISABLE.getDesc());
        return set;
    }

}
