package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/3/11 20:46
 */
@Data
public class QuerySubCaseListReq extends PageBaseQuery {

    /** 流程用例ID */
    private Long id;

    /** 用例名称 */
    private Long taskId;
}
