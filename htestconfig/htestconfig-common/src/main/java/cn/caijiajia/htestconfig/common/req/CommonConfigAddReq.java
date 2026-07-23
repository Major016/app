package cn.caijiajia.htestconfig.common.req;

import lombok.Data;

/**
 * 通用配置新增请求
 */
@Data
public class CommonConfigAddReq {

    /** 配置键，唯一标识 */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 配置描述 */
    private String description;

    /** 是否启用：0-禁用|1-启用 */
    private Integer isEnabled;
}

