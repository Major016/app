package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-附件表
 */
@Data
public class KnowledgeBaseAttachment {

    @Id
    private Long id;

    /** 附件类型 */
    private String attachmentType;

    /** 附件名称 */
    private String attachmentName;

    /** 附件存储路径 */
    private String attachmentPath;

    /** 附件描述 */
    private String attachmentDesc;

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


