package cn.caijiajia.htestcoverage.enums;

import cn.caijiajia.htestcoverage.common.resp.EnumResp;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * 制品状态枚举
 *
 * @author weiwenzhe
 * @date 2020/6/23
 */
@Getter
@AllArgsConstructor
public enum ProductStatusEnum {

    UNKNOWN("unknown", "未知"),
    INIT("init", "初始化"),
    TEST_CANCEL("testCancel", "测试未通过"),
    MICRO_PASS("microPass", "微环境测试通过"),
    MANUAL_SMOKE_TESTING("manualSmokeTesting", "手工冒烟"),
    FAILURE("deserted", "废弃"),
    PUBLISHABLE("publishable", "可发布"),
    PRE_DEPLOY("preDeploy", "预发已发布"),
    DEPLOYED("deployed", "已部署"),
    VERIFIED("verified", "已验证"),
    ROLL_BACK("rollBack", "已回滚"),
    PRE_PUBLISHABLE("prePublishable", "预发可发布");

    private String name;

    private String desc;

    public static List<EnumResp> productStatusMap() {
        List<EnumResp> lists = new ArrayList<>();
        for (ProductStatusEnum productStatusEnum : EnumSet.allOf(ProductStatusEnum.class)) {
            lists.add(EnumResp.builder()
                    .label(productStatusEnum.desc)
                    .value(productStatusEnum.name)
                    .build());
        }
        return lists;
    }

    public static ProductStatusEnum getByName(String name) {
        for (ProductStatusEnum productStatus : ProductStatusEnum.values()) {
            if (productStatus.getName().equals(name)) {
                return productStatus;
            }
        }
        throw new EnumConstantNotPresentException(ProductStatusEnum.class, name);
    }
}
