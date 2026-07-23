package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/4/20 10:33
 */
@Data
public class AddEntryReq {

    /** 名称 */
    private String name;

    /**  类型 */
    private Integer type;

    /** 应用名 */
    private String app;

    /** 状态 */
    private Integer status;

    /** 组装适配器 */
    private String assembleAdapter;

    /** 通讯适配器 */
    private String protocolAdapter;

    /** 解析适配器 */
    private String parseAdapter;

    /** 描述 */
    private String description;

}
