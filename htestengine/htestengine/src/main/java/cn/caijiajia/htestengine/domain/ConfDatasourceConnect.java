package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Data
public class ConfDatasourceConnect {

    @Id
    private Long id;

    /** 数据源ID */
    private Long datasourceId;

    /** 名称 */
    private String name;

    /** 环境 */
    private String env;

    /** 连接地址 */
    private String url;

    /** 数据库，用户名 */
    private String username;

    /** 数据库，密码，加密存储 */
    private String password;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
