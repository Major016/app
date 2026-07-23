package cn.caijiajia.htestauto.domain;


import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class StandardMockReplyLog {
    /**
     * 主键ID
     */
    @Id
    private Long id;
    /**
     * 接口ID
     */
    private Long interfaceId;
    /**
     * 请求日志
     */
    private String reqLog;

    /**
     * 响应日志
     */
    private String respLog;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 场景ID
     */
    private Long  sceneId;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}