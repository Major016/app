package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-功能表
 */
@Data
public class KnowledgeBaseFunction {

    @Id
    private Long id;

    /** 功能名称 */
    private String functionName;

    /** 功能类型：0-核心功能|1-普通功能 */
    private Integer functionType;

    /** 模块状态：0-无效｜1-有效 */
    private Integer functionStatus;

    /** 所属模块ID */
    private Long moduleId;

    /**
     * 功能优先级
     */
    private String functionPriority;

    /** 功能描述 */
    private String functionDesc;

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


