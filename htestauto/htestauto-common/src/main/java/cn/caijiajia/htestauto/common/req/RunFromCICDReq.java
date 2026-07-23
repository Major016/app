package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/22 14:15
 */

@Data
public class RunFromCICDReq {

    /**
     * jenkins流水线编号
     */
    private String runId;

    /**
     * 环境
     */
    private String env = "SIT";

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用版本
     */
    private String appVersion;

}
