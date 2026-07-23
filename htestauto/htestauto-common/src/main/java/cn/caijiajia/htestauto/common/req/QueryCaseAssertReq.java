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
public class QueryCaseAssertReq extends PageBaseQuery{

    /** 用例ID */
    private Long caseId;

    private String env = "SIT";

    /** 1-传值；2-检查点 */
    private Integer type;
}
