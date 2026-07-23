package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-规则表
 */
@Data
public class KnowledgeBaseRule {

    @Id
    private Long id;

    /** 规则类型 */
    private String ruleType;

    /** 规则描述 */
    private String ruleDesc;

    /** 所属功能点版本ID */
    private Long featureVersionId;

    /** 排序顺序 */
    private Integer orderIndex;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


