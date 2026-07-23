package cn.caijiajia.htestconfig.dto.chat.req;

import cn.caijiajia.htestconfig.common.req.PageBaseQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 对话消息记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatConversationMessageReq extends PageBaseQuery {

    @Id
    private Long id;

    /** 会话ID */
    private Long sessionId;

    /** 角色 */
    private String role;

    /** 消息内容 */
    private String content;

    /** 处理状态: 0-未处理 | 1-已处理 */
    private Integer status;

    /** 聊天类型：1-用例生成｜2-规则生成｜3-聊天助手 */
    private String chatType;

    /** 消息Key */
    private String messageKey;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


