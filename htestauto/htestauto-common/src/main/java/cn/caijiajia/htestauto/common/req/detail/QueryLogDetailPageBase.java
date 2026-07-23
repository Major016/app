package cn.caijiajia.htestauto.common.req.detail;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/11
 */
@Data
public class QueryLogDetailPageBase extends PageBaseQuery {

    /** 用例ID */
    private Long caseId;

    /** 执行记录ID */
    private Long runLogId;
}
