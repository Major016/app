package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/7 17:51
 **/

@Data
public class QueryMockFunctionReq extends PageBaseQuery {

    /**
     * 函数功能说明
     */
    private String name;

    /**
     * 函数名称
     */
    private String functionName;

}
