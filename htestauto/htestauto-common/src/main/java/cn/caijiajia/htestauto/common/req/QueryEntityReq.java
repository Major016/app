package cn.caijiajia.htestauto.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class QueryEntityReq extends PageBaseQuery{

    /** 类型
     * 1-api；2-db;3-web模板
     * */
    private Integer type;

    private String app;

    private String name;

    private String apiId;
}
