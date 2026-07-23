package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-模块表
 */
@Data
public class KnowledgeBaseModule {

    @Id
    private Long id;

    /** 模块名称 */
    private String moduleName;

    /** 模块类型：0-核心模块|1-普通模块 */
    private Integer moduleType;

    /** 模块状态：0-无效｜1-有效 */
    private Integer moduleStatus;

    /** 所属产品ID */
    private Long productId;

    /**
     * 模块优先级
     */
    private String modulePriority;

    /** 模块描述 */
    private String moduleDesc;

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


