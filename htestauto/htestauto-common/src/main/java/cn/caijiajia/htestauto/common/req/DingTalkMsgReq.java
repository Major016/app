package cn.caijiajia.htestauto.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 钉钉机器人消息请求对象
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/24 19:53
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DingTalkMsgReq {

    /**
     * 机器人的编码
     */
    private String robotCode;

    /**
     * 用户的userid
     */
    private List<String> userIds;

    /**
     * 消息的msgKey
     */
    private String msgKey;

    /**
     * 消息体
     */
    private String msgParam;
}
