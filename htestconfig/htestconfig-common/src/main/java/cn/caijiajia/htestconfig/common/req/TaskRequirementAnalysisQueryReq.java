package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 需求分析基本信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskRequirementAnalysisQueryReq  extends PageBaseQuery{

    private Long id;

    /** 任务ID，关联task_management表 */
    private Long taskId;

    /** 需求概述 */
    private String requirementOverview;

    /** 综合评分（0-100分） */
    private String totalScore;

    /** 质量评级：优秀|良好|一般|较差|很差 */
    private String qualityRating;

    /** 核心建议 */
    private String coreSuggestion;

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

