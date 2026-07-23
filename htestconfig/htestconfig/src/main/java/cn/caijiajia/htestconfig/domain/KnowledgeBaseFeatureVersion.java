package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 测试知识库-功能点版本表
 */
@Data
public class KnowledgeBaseFeatureVersion {

    @Id
    private Long id;

    /** 所属功能点ID */
    private Long featureId;

    /** 版本号 */
    private String versionNumber;

    /** 版本描述 */
    private String versionDesc;

    /** 版本状态：0-草稿|1-已上线|2-已下线 */
    private Integer versionStatus;

    /** 需求ID */
    private String reqNo;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


