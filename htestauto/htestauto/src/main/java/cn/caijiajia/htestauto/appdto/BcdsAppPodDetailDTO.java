package cn.caijiajia.htestauto.appdto;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/10/15 15:11
 */
@Data
public class BcdsAppPodDetailDTO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 当前制品版本
     */
    private String version;

    /**
     * 微环境
     */
    private String microEnv;

}
