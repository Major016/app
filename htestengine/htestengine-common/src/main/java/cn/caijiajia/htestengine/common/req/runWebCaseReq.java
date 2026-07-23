package cn.caijiajia.htestengine.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/12 14:31
 */

@Data
public class runWebCaseReq {

    /**
     * 测试用例Id
     */
    private Long caseId;

    /**
     * 运行日志Id
     */
    private Long runId;

    /**
     * 步骤Id
     */
    private Long stepId;

    /**
     * Python脚本
     */
    private String script;

    /**
     * 运行参数
     */
    private List<Object> inputParam;

}
