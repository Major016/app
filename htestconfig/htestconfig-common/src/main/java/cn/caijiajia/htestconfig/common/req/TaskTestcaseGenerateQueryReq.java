package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用例生成表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskTestcaseGenerateQueryReq extends PageBaseQuery {

    private Long id;

    /** 任务ID，关联task_management表 */
    private Long taskId;

    /** 用例名称 */
    private String caseName;

    /** 所属模块 */
    private String moduleName;

    /** 所属功能 */
    private String functionName;

    /** 所属功能点 */
    private String featureName;

    /** 类型：功能测试-functional */
    private String type;

    /** 用例用途：1-功能测试|2-冒烟测试|3-验收测试|4-UED验收|5-性能测试|6-安全测试|7-验证测试|8-冒烟&验证 */
    private Integer purpose;

    /** 性质：1-正例|2-反例 */
    private Integer nature;

    /** 优先级：P0|P1|P2 */
    private String priority;

    /** 前置条件 */
    private String precondition;

    /** 测试步骤(JSON格式) */
    private String testSteps;

    /** 入库状态：0-未入库|1-已入库 */
    private Integer storageStatus;

    /** 排序序号 */
    private Integer sortOrder;

    /** 是否删除：0-未删除|1-已删除 */
    private Integer isDel;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

