package cn.caijiajia.htestauto.domain;

import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author chenjincheng
 * @date 2024/7/22
 */
@Data
public class CaseSetRun {

    @Id
    private Long id;

    /** 执行集ID */
    private Long caseSetId;

    /** 执行集触发类型
     * @see TaskTypeEnum
     */
    private String type;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 任务名
     */
    private String taskName;

    /**
     * CICD触发ID
     */
    private String runId;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 应用版本
     */
    private String appVersion;

    /**
     * 执行用例总数
     */
    private Integer total;

    /**
     * 执行成功用例数
     */
    private Integer success;

    /**
     * 执行失败用例数
     */
    private Integer fail;

    /**
     * 执行开始时间
     */
    private Date startAt;

    /**
     * 执行结束时间
     */
    private Date endAt;

    /**
     * 执行时长
     */
    private Long duration;

    /**
     * 执行状态
     * 0-待处理，1-处理中，2-处理失败，3-处理成功
     */
    private Integer status = 0;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String appList;
}
