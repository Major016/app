package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 对话附件记录表
 */
@Data
public class ChatConversationAttachment {

    @Id
    private Long id;

    /** 会话ID */
    private Long messageId;

    /** 文件名 */
    private String fileName;

    /** 文件类型 */
    private String fileType;

    /** 文件地址 */
    private String fileUrl;

    /** 附件解析后的内容 */
    private String parsedContent;

    /** 是否删除：0-否｜1-是 */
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


