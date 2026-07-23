package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 自动生成规则表
 */
@Data
public class ChatGenerateRule {

    @Id
    private Long id;

    /** 消息ID */
    private Long messageId;

    /** 规则类型:界面与交互规则|字段校验规则|状态流转规则|计算与逻辑规则|联动与依赖规则|权限与可见性规则|提示与反馈规则|兼容与性能规则 */
    private String ruleType;

    /** 规则描述 */
    private String ruleDesc;

    /** 优先级：0-P0|1-P1|2-P2 */
    private Integer rulePriority;

    /** 是否采纳： 0-默认| 1-点赞| 2-点踩 */
    private Integer ruleAccept;

    /** 产品名称 */
    private String product;

    /** 模块名称 */
    private String moduleName;

    /** 功能名称 */
    private String functionName;

    /** 功能点名称  */
    private String featureName;

    /** 序号 */
    private String indexNum;

    /** 拓展字段 */
    private String ext;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
