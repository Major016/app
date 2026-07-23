package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/26 16:44
 */
public enum DingTalkMsgTemplateEnum {
    AUTOMATED_CICD_MESSAGE_ENUM("AUTOMATED_CICD_MESSAGE_ENUM", "自动化测试-CICD任务通知"),

    AUTOMATED_TIMED_MESSAGE_ENUM("AUTOMATED_TIMED_MESSAGE_ENUM", "自动化测试-定时任务通知"),
    AUTOMATED_API_CHANGED_INFO("AUTOMATED_API_CHANGED_INFO", "自动化测试-接口变更任务通知"),
    AGENT_HEARTBEAT_EXCEPTION_INFO("AGENT_HEARTBEAT_EXCEPTION_INFO", "执行Agent心跳检测异常通知"),
    MOCK_SCENE_CHANGED_NOTICE("MOCK_SCENE_CHANGED_NOTICE", "MOCK平台场景信息变更通知")
    ;

    private final String key;
    private final String desc;

    DingTalkMsgTemplateEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    public String getKey() {
        return key;
    }

    public String getDesc() {
        return desc;
    }

    public static DingTalkMsgTemplateEnum getEnumByCode(String key) {
        for (DingTalkMsgTemplateEnum c : DingTalkMsgTemplateEnum.values()) {
            if (c.getKey().equalsIgnoreCase(key)) {
                return c;
            }
        }
        return null;
    }

}
