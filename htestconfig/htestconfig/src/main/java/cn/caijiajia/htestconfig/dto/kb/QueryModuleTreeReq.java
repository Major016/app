package cn.caijiajia.htestconfig.dto.kb;

import lombok.Data;

/**
 * 查询模块树结构请求参数
 */
@Data
public class QueryModuleTreeReq {

    /** 产品ID（必填） */
    private Long productId;

    /** 模块名（可选，模糊查询） */
    private String moduleName;

    /** 功能名（可选，模糊查询） */
    private String functionName;
}








