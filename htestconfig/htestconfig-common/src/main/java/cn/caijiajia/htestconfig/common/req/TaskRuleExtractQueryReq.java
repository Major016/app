package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 规则提取表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskRuleExtractQueryReq extends PageBaseQuery{

    private Long id;

    /** 任务ID，关联task_management表 */
    private Long taskId;

    /** 规则描述 */
    private String ruleDesc;

    /** 规则类型：UI交互规则|状态流转规则|逻辑处理规则|权限控制规则|字段校验规则|计算规则|联动与依赖规则|提示与反馈规则|兼容与性能规则 */
    private String ruleType;

    /** 优先级：P0|P1|P2｜P3 */
    private String rulePriority;

    /** 所属模块 */
    private String moduleName;

    /** 所属功能 */
    private String functionName;

    /** 所属功能点 */
    private String featureName;

    /** 知识库-功能点ID */
    private Long featureId;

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

