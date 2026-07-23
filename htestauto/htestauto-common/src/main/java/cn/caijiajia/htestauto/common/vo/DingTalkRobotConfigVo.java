package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * 机器人配置
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/24 19:56
 */
@Data
public class DingTalkRobotConfigVo {

    /**
     * 已创建的企业内部应用的AppKey。
     */
    private String appKey;

    /**
     * 已创建的企业内部应用的AppSecret。
     */
    private String appSecret;

    /**
     * 应用ID。
     */
    private String appCode;

    /**
     * 已创建的企业内部应用的机器人AppKey。
     */
    private String robotKey;

    /**
     * 已创建的企业内部应用的机器人AppSecret。
     */
    private String robotSecret;

    /**
     * 机器人ID
     */
    private String robotCode;

    /**
     * 消息模板key。
     */
    private String msgKey;

    /**
     * 出口网关url配置
     */
    private String dingtalkUrl;

}
