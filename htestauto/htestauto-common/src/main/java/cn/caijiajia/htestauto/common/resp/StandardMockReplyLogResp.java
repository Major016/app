package cn.caijiajia.htestauto.common.resp;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StandardMockReplyLogResp {

    /**
     * 主键ID
     */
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

    /**
     * 是否为当前场景的响应日志
     */
    private Boolean isCurScene = false;

    private String sceneName;
}