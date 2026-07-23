package cn.caijiajia.htestengine.dto;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/28 11:38
 */

@Data
public class TmplCodeInfo {

    private Long runLogId;

    private Long caseId;

    private String env;

    /**
     * 远程地址
     */
    private String remoteHost;

    /**
     * 远程端口
     */
    private String remotePort;

    /**
     * 是否新建浏览器
     */
    private Boolean newBrowser;

    /**
     * 模板定义，组装框架后的代码数据
     */
    private String entityCodeDetail;

}
