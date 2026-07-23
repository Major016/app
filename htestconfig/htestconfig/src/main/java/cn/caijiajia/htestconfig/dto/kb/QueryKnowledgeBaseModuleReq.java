package cn.caijiajia.htestconfig.dto.kb;

import lombok.Data;

@Data
public class QueryKnowledgeBaseModuleReq {

    private String moduleName;
    private Integer moduleType;
    private Integer moduleStatus;
    private Long productId;
    private String owner;

    private int pageNum = 1;
    private int pageSize = 10;
}


