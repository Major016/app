package cn.caijiajia.htestauto.common.req.func;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/11 16:16
 **/
@Data
public class QuerySubFuncListReq extends PageBaseQuery {

    /**
     * 模块Id
     */
    private Long moduleId;

    /**
     * 函数名
     */
    private String funcName;

    /**
     * 函数功能名
     */
    private String name;

    /**
     * 负责人
     */
    private String owner;

    /**
     * 负责组
     */
    private String org;


    /**
     * 其他搜索条件（另一个页面：函数名或功能名）
     */
    private String search;


















}
