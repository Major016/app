package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class CaseRunStepVO {

    private Long id;

    /** 执行记录ID */
    private Long runLogId;

    /** 步骤类型
     * */
    private Integer type;

    /** 步骤类型名称 */
    private String typeName;

    /** 执行状态
     * */
    private Integer runStatus;

    /** 执行耗时 */
    private Long runDuration;

    /** 执行开始时间，ms */
    private String runStart;

    /** 执行结束时间，ms */
    private String runEnd;

    /** 执行结果描述 */
    private String runResult;
}
