package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/3 14:50
 */

@Data
public class AgentRunVo {

    // 请求路径
    private String path;

    // 请求方法
    private String method;

    /**
     * 最大超时时间
     */
    private Integer maxTimeout;

    /**
     * 间隔时间
     */
    private Integer intervalTime;

}
