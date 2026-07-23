package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class TaskCaseRunLog {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 用例ID
     */
    private Long caseId;

    /**
     * 父执行记录logId，即子用例对应的流程用例执行logId
     */
    private Long parentRunLogId;

    /**
     * 执行环境，DEV/SIT/PRE
     */
    private String runEnv;

    /**
     * 执行状态
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     */
    private Integer runStatus;

    /**
     * 执行耗时
     */
    private Long runDuration;

    /**
     * 执行开始时间戳，毫秒
     */
    private Long runStart;

    /**
     * 执行结束时间戳，毫秒
     */
    private Long runEnd;

    /**
     * 执行人中文名
     */
    private String runBy;

    /**
     * 执行结果
     */
    private String runResult;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}