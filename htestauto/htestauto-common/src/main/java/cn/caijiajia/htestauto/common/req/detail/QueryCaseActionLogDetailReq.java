package cn.caijiajia.htestauto.common.req.detail;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/11
 */
@Data
public class QueryCaseActionLogDetailReq extends QueryLogDetailPageBase {

    /** 前置还是后置动作,1-前置动作；2-后置动作
     * @see cn.caijiajia.htestauto.dto.enums.CaseActionType
     * */
    private Integer category;
}
