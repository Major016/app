package cn.caijiajia.htestconfig.dto.chat.req;

import cn.caijiajia.htestconfig.common.req.PageBaseQuery;
import com.google.common.base.CaseFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 自动生成规则表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatGenerateRuleListReq extends PageBaseQuery {

    @Id
    private Long id;

    /** 消息ID */
    private Long messageId;

    /** messageKey */
    private String messageKey;

    /** 规则类型:界面与交互规则|字段校验规则|状态流转规则|计算与逻辑规则|联动与依赖规则|权限与可见性规则|提示与反馈规则|兼容与性能规则 */
    private String ruleType;

    /** 规则描述 */
    private String ruleDesc;

    /** 优先级：0-P0|1-P1|2-P2 */
    private String rulePriority;

    /** 是否采纳： 0-默认| 1-点赞| 2-点踩 */
    private String ruleAccept;

    /** 产品名称 */
    private String product;

    /** 模块名称 */
    private String moduleName;

    /** 功能名称 */
    private String functionName;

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


    public String[] getRuleAccept() {
        if (ruleAccept == null) {
            return null;
        }
        return ruleAccept.split(",");
    }

    public String[] getRulePriority() {
        if (rulePriority == null) {
            return null;
        }
        return rulePriority.split(",");
    }

    public String[] getRuleType() {
        if (ruleType == null) {
            return null;
        }
        return ruleType.split(",");
    }

    /**
     * 排序字段
     */
    private String sortBy = "id";
    /**
     * 排序方式
     */
    private String direct = "DESC";

    public String getSortBy() {
        return CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, this.sortBy);
    }
}
