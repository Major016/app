package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Data
public class CaseSetInfo {

    @Id
    private Long id;

    /** 执行集名称 */
    private String name;

    /** 环境 */
    private String env;

    /** 执行方式：1-并行, 2-串行 */
    private Integer runMode;

    /** 应用，逗号分割 */
    private String app;

    /** cron表达式 */
    private String cronExpress;

    /** 下次执行时间，单位：s */
    private Long nextRunTime;

    /** 状态：1-有效, 0-无效 */
    private Integer status;

    /** 负责人 */
    private String owner;

    /** 负责人所在组 */
    private String org;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
