package cn.caijiajia.htestauto.dto.api.change;

/**
 * 对比目标类型
 */
public enum VsGoalType {
    ONLINE("同生产"), DESIGN("同设计");
    private String desc;

    VsGoalType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
