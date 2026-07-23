package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 任务执行运行日志表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskExecutionLogQueryReq extends PageBaseQuery {

    private Long id;

    /** 任务ID，关联task_management表 */
    private Long taskId;

    /** 关联ID：需求分析ID/规则提取ID/用例生成ID */
    private Long processId;

    /** 处理类型：1-文档预处理|2-图片预处理|3-需求分析|4-规则提取|5-用例生成 */
    private Integer processType;

    /** 开始分析时间 */
    private LocalDateTime startTime;

    /** 分析结束时间 */
    private LocalDateTime endTime;

    /** 处理结果：0-处理中|1-成功|2-失败 */
    private Integer processResult;

    /** 处理结果详情 */
    private String resultDetail;

    /** OSS存储路径 */
    private String ossPath;

    /** 数据类型 */
    private String dataType;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

