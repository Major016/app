package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class AddDatasourceParamReq {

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
}
