package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 会话信息表
 */
@Data
public class ChatConversationSession {

    @Id
    private Long id;

    /** 用户ID */
    private String userId;

    /** 用户名称 */
    private String userName;

    /** 是否当前会话：0-否｜1-是 */
    private Integer isCurrent;

    /** 模型名称 */
    private String modelName;

    /** 聊天类型：1-用例生成｜2-规则生成｜3-聊天助手 */
    private String chatType;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


