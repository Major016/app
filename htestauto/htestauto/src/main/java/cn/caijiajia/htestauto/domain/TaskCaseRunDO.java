package cn.caijiajia.htestauto.domain;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Data
public class TaskCaseRunDO extends BaseDO<Long> {

    /** 任务ID */
    private Long taskId;

    /** 用例ID */
    private Long caseId;

    /** 用例类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseTypeEnum
     * */
    private Integer caseType;

    /** 最新执行记录ID */
    private Long lastRunLogId;

    /** 执行次数 */
    private Integer runTimes;

    /** 执行环境 */
    private String runEnv;

    /** 执行状态
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     * */
    private Integer runStatus;

    /** 执行耗时，单位：ms */
    private Long runDuration;

    /** 开始时间戳，精确到毫秒 */
    private Long runStart;

    /** 结束时间戳，精确到毫秒 */
    private Long runEnd;

    /** 执行人 */
    private String runBy;

    /** 执行结果说明，当执行通过，该字段为空 */
    private String runResult;

    /**
     * 执行失败类型
     */
    private Integer failType;

    /**
     * 执行失败结果
     */
    private String failResult;
}
