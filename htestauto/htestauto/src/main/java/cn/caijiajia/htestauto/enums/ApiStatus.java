package cn.caijiajia.htestauto.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
public enum ApiStatus {

    DESIGN("设计中"),
    //    PENDING_REVIEW("待评审"),
//    REVIEW_PASS("评审通过"),
//    REVIEW_DENY("评审不通过"),
    ONLINE("已上线"),
    DEPRECATED("将废弃"),
    OFFLINE("已下线"),
    DESIGN_COMPLEMENT("已完成"),
    DESIGN_DEPRECATED("已废弃"),
    ;

    private final String statusName;

    ApiStatus(String statusName) {
        this.statusName = statusName;
    }

    public String getStatusName() {
        return statusName;
    }

    @Override
    public String toString() {
        return statusName;
    }

    public static List<String> normalStatus() {
        List<String> result = new ArrayList<>(8);
//        result.add(DESIGN_COMPLEMENT.name());
        result.add(ONLINE.name());
        return result;
    }
}
