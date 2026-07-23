package cn.caijiajia.htestcoverage.enums;

import cn.caijiajia.htestcoverage.common.resp.EnumResp;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

/**
 * @author liyuhong
 * @description: 环境
 * @date 2020-02-28 11:15
 **/
@AllArgsConstructor
@Getter
public enum EnvType {
    /**
     * 开发
     */
    DEV("dev", "snapshot-"),

    /**
     * 测试
     */
    SIT("sit", "release-"),

    /**
     * 预发
     */
    PRE("pre", "release-"),

    /**
     * 生产
     */
    PROD("prod", "release-");

    private static final Map<String, EnvType> ENV_TYPE_MAP = new HashMap<>();

    static {
        for (EnvType envType : EnvType.values()) {
            ENV_TYPE_MAP.put(envType.getName(), envType);
        }
    }

    private String name;
    private String productPrefix;

    public static List<EnumResp> envTypeMap() {
        List<EnumResp> lists = new ArrayList<>();
        for (EnvType envType : EnumSet.allOf(EnvType.class)) {
            lists.add(EnumResp.builder()
                    .label(envType.name)
                    .value(envType.name)
                    .build());
        }
        return lists;
    }

    public static EnvType getByName(String name) {
        EnvType envType = ENV_TYPE_MAP.get(name);
        if (envType == null) {
            throw new EnumConstantNotPresentException(EnvType.class, name);
        }
        return envType;
    }
}
