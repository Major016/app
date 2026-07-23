package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 通用配置表
 */
@Data
public class CommonConfig {

    @Id
    private Long id;

    /** 配置键，唯一标识 */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 配置描述 */
    private String description;

    /** 是否启用：0-禁用|1-启用 */
    private Integer isEnabled;

    /** 是否删除：0-未删除|1-已删除 */
    private Integer isDel;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

