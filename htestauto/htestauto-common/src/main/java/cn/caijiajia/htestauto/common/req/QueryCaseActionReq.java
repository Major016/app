package cn.caijiajia.htestauto.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryCaseActionReq extends PageBaseQuery{

    /** 用例ID */
    private Long caseId;

    private String env = "SIT";

    /** 类型，1-前置动作；2-后置动作 */
    private Integer category;
}
