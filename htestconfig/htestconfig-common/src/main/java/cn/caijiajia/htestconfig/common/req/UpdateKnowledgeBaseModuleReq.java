package cn.caijiajia.htestconfig.common.req;

import lombok.Data;

@Data
public class UpdateKnowledgeBaseModuleReq {
    /** 模块名称 */
    private String moduleName;

    /** 模块类型：0-核心模块|1-普通模块 */
    private Integer moduleType;

    /** 模块状态：0-无效｜1-有效 */
    private Integer moduleStatus;

    /** 所属产品ID */
    private Long productId;

    /** 模块描述 */
    private String moduleDesc;

    /** 负责人 */
    private String owner;

}


