package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-来源表
 */
@Data
public class KnowledgeBaseSource {

    @Id
    private Long id;

    /** 来源类型 */
    private String sourceType;

    /** 来源名称 */
    private String sourceName;

    /** 来源描述 */
    private String sourceDesc;

    /** 关联实体类型 */
    private String parentType;

    /** 关联实体ID */
    private Long parentId;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


