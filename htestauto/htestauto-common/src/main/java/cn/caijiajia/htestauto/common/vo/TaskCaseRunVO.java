package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/27
 */
@Data
public class TaskCaseRunVO {

    private Long id;

    private String name;

    private Long taskId;

    private Long caseId;

    private Integer caseType;

    private Long lastRunLogId;

    private Integer runTimes;

    private String runEnv;

    private Integer runStatus;

    private Long runDuration;

    /** 开始时间戳，精确到毫秒 */
    private Long runStart;

    /** 执行开始时间，格式：2024-01-01 12:00:01 */
    private String runStartTime;

    /** 结束时间戳，精确到毫秒 */
    private Long runEnd;

    /** 执行结束时间，格式：2024-01-01 12:00:01 */
    private String runEndTime;

    private String runBy;

    private String runResult;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 失败原因类型 @see cn.caijiajia.htestauto.dto.enums.CaseRunFailResultEnum
     */
    private Integer failType;

    /** 失败原因 */
    private String failResult;

}
