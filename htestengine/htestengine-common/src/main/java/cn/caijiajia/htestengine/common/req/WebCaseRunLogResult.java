package cn.caijiajia.htestengine.common.req;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/30 17:54
 **/
@Data
public class WebCaseRunLogResult {

//    /** 用例执行轮次ID*/
//    private Long runId;

    /** 用例执行轮次ID */
    private Long runLogId;

    /** 测试模板步骤ID*/
    private Long stepId;

    /** RunStatusEnum：1-未执行 2-排队中 3-执行中 4-成功 5-失败 */
    private String runResult;

    /** 执行结果描述*/
    private String runRemark;
}
