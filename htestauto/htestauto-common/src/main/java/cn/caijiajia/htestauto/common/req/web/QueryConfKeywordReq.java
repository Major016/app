package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/23 11:41
 **/
@Data
public class QueryConfKeywordReq extends PageBaseQuery {

    /** 关键字，例如：getUuid */
    private String name;

    /** 功能名，例如：获取UUID */
    private String functionName;

    /** 关键字类型：0-方法、1-框架 */
    private List<Integer> typeList;

    /** 状态：0-停用、1-启用 */
    private List<Integer> statusList;

    /**引擎-selenium,playwright */
    private List<String> engineList;

    /** 更新人 */
    private String updatedBy;

    /** 负责人 */
    private String owner;

    /** 负责组 */
    private String org;

    private String execEngine;
}
