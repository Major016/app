package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/19 14:46
 **/
@Data
public class QueryTaskEntityReq extends PageBaseQuery {

    /** 任务编号 */
    private Long taskId;

    /** 模板名称 */
    private String name;

    private Integer type;

}
