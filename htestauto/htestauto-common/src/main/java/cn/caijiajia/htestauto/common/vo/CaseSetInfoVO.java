package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/7
 */
@Data
public class CaseSetInfoVO {

    private Long id;

    /** 执行集名称 */
    private String name;

    private String env;

    /** 执行模式，1-并行, 2-串行 */
    private Integer runMode;

    private String owner;

    private String org;

    /** 状态，1-有效；0-无效 */
    private Integer status;

    private List<String> appList;

    private String app;

    /** cron表达式 */
    private String cronExpress;

    private Long nextRunTime;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
