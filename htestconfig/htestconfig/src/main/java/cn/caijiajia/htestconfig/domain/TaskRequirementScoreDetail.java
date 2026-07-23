package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求分析评分依据表
 */
@Data
public class TaskRequirementScoreDetail {

    @Id
    private Long id;

    /** 需求分析ID，关联requirement_analysis表 */
    private Long analysisId;

    /** 评分维度：完整性|清晰性|可测性|一致性|逻辑性 */
    private String dimension;

    /** 权重百分比(1-100) */
    private Integer weight;

    /** 评分(1-10) */
    private BigDecimal score;

    /** 评分原因 */
    private String scoreReason;

    /** 排序序号 */
    private Integer sortOrder;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

