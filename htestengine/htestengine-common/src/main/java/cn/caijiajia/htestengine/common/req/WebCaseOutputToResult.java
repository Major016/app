package cn.caijiajia.htestengine.common.req;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/15 11:47
 **/
@Data
public class WebCaseOutputToResult {

    /** 用例执行轮次ID */
    private Long runLogId;

    /** 测试模板步骤ID*/
    private Long stepId;

    /** 输出方式（枚举值：PRINT, FILE） */
    private String outputType;

    /** 输出名称 */
    private String outputName;

    /** 输出数据 */
    //private String outputData;

}
