package cn.caijiajia.htestconfig.common.vo;

import lombok.Data;

@Data
public class KnowledgeBaseModuleVO {
    private Long id;
    private String moduleName;
    private Integer moduleType;
    private Integer moduleStatus;
    private Long productId;
    private String moduleDesc;
    private String owner;
    private String createdBy;
    private String updatedBy;
}


