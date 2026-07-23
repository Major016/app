package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Data
public class TaskCaseRun {

    @Id
    private Long id;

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

    /** 结束时间戳，精确到毫秒 */
    private Long runEnd;

    private String runBy;

    private String runResult;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
