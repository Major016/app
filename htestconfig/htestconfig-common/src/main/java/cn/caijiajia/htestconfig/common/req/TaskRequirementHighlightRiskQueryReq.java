package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 需求亮点与风险表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskRequirementHighlightRiskQueryReq extends PageBaseQuery{

    private Long id;

    /** 需求分析ID，关联requirement_analysis表 */
    private Long analysisId;

    /** 类型：1-需求亮点|2-需求风险 */
    private Integer type;

    /** 分类名称（亮点类别或风险类别） */
    private String category;

    /** 子分类 */
    private String subCategory;

    /** 严重程度：P1(高)|P2(中)|P3(低)|P4(微小)，仅风险项有 */
    private String severityLevel;

    /** 亮点/风险描述 */
    private String description;

    /** 来源(PRD原文引用) */
    private String sourceQuote;

    /** 改进建议 */
    private String improvementSuggestion;

    /** 排序序号 */
    private Integer sortOrder;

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

