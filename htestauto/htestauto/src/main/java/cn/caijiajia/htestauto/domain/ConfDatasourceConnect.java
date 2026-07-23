package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Data
public class ConfDatasourceConnect {

    @Id
    private Long id;

    /** 数据源ID */
    private Long datasourceId;

    private String name;

    private String env;

    private String url;

    private String username;

    /** 密码，加密存储 */
    private String password;

    private String createdBy;

    private String updatedBy;

    private String createdAt;

    private String updatedAt;

}
