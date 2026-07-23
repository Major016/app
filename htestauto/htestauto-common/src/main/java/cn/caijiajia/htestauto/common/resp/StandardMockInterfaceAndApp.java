package cn.caijiajia.htestauto.common.resp;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StandardMockInterfaceAndApp {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 接口名称
     */
    private String name;
    /**
     * 应用ID
     */
    private Long applicationId;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 接口url
     */
    private String url;
    /**
     * 接口请求方式
     */
    private String method;
    /**
     * mock开关：1-开启，0-关闭
     */
    private Integer switchFlag;
    /**
     * 接口来源，0:API平台|1:其他
     */
    private Integer source;
    /**
     * 被测对象ID，如：apicenter平台apiId
     */
    private String entityId;
    /**
     * 描述
     */
    private String description;
    /**
     * 是否删除
     */
    private Integer isDel;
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
}