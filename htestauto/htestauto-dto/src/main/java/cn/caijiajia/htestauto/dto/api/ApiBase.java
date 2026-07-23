package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ApiBase {

    /**
     * PK，唯一值
     */
    private Long id;
    /**
     * 应用名
     */
    private String context;
    /**
     * Http Method
     */
    private String method;
    /**
     * 路径
     */
    private String url;
    /**
     * API唯一标识
     */
    private String apiId;

    /**
     * 是否过期
     */
    private Boolean deprecated;

    /**
     * API名称
     */
    private String apiName;
    /**
     * API 版本
     */
    private String apiVersion;
    /**
     * API状态
     */
    private ApiStatus apiStatus;
    /**
     * API等级
     */
    private ApiLevel apiLevel;

    /**
     * controller 名称, 如果不在页面上修改，与folderName名称一样
     */
    private String controller;

    /**
     * API描述
     */
    private String apiNote;

    /**
     * 设计类型
     */
    private String designType;

    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;
}
