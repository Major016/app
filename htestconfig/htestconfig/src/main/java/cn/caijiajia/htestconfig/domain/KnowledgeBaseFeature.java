package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-功能点表
 */
@Data
public class KnowledgeBaseFeature {

    @Id
    private Long id;

    /** 功能点名称 */
    private String featureName;

    /** 重要等级：P0|P1|P2｜P3 */
    private String featurePriority;

    /** 所属功能ID */
    private Long functionId;

    /**
     * 功能点描述
     */
    private String featureDesc;

    /** 负责人 */
    private String owner;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


