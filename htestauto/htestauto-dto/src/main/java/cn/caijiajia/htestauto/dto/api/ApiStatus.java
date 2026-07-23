package cn.caijiajia.htestauto.dto.api;

/**
 * @author chenxiao
 * @date 2024/5/8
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

    // You can add any additional methods or logic as needed

    public static ApiStatus fromStatusName(String statusName) {
        for (ApiStatus status : values()) {
            if (status.getStatusName().equalsIgnoreCase(statusName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("No matching constant for [" + statusName + "]");
    }

    @Override
    public String toString() {
        return statusName;
    }
}
