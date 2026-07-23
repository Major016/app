package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class StandardMockSceneDetail {

    private Long id;
    /**
     * 接口ID
     */
    private Long interfaceId;
    /**
     * 使用场景
     */
    private String scene;
    /**
     * 优先级
     */
    private Integer priority;
    /**
     * 响应来源，0:API平台|1:自定义
     */
    private Integer source;
    /**
     * 响应接口ID，如：apicenter平台apiId
     */
    private String entityId;

    /**
     * 接口：{apiUrl}-{接口名称}；
     *
     * */
    private String entityName;
    /**
     * 响应接口路径
     */
    private String entityPath;

    /**
     * 响应接口请求方式
     */
    private String method;

    /**
     * 响应接口版本，例如：v1.0
     */
    private String entityVersion;

    /**
     * 请求入口ID
     */
    private Long entryId;

    /** 请求入口名称 */
    private String entryName;

    /**
     * mock开关：1-开启，0-关闭
     */
    private Integer switchFlag;
    /**
     * 状态码
     */
    private Integer statusCode;
    /**
     * 是否超时：1-是，0-否
     */
    private Integer isTimeout;
    /**
     * 超时时间(s)
     */
    private Long timeout;
    /**
     * mock变更通知开关：1-开启，0-关闭
     */
    private Integer noticeFlag;
    /**
     * 关注人，多个关注人用逗号分割
     */
    private String noticer;
    /**
     * 描述
     */
    private String description;
    /**
     * 是否删除：0-不删除，1-删除
     */
    private Integer isDel;
    /**
     * 负责人中文名
     */
    private String owner;
    /**
     * 创建人中文名
     */
    private String createdBy;
    /**
     * 更新人中文名
     */
    private String updatedBy;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 关注人，多个关注人用逗号分割
     */
    private List<String> userList;
}