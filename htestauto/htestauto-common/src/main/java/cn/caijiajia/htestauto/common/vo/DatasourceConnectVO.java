package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class DatasourceConnectVO {

    private Long id;

    /** 数据源ID */
    private Long datasourceId;

    /** 环境 */
    private String env;

    /** 连接地址 */
    private String url;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;
}
