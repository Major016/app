package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
public class TestEntity {

    @Id
    private Long id;

    /** 类型，1-API;2-WEB;3-DBS;4-APP
     * @see cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum
     * */
    private Integer type;

    /** apiId,来源于apicenter */
    private String key;

    /** api名称或者模板名称 */
    private String name;

    /** 接口方法，例如: GET/POST/PUT/DELETE */
    private String method;

    /** 接口path */
    private String path;

    /** 版本，例如：V1.0 */
    private String version;

    /** 状态
     * 状态：接口状态（来源于apicenter）
     * 模板状态（NEW-新建、DESIGN-设计中、ONLINE-已发布、OFFLINE-已下线、ABANDONED-已废弃）
     * */
    private String status;

    /** 脚本语言：python、sql */
    private String scriptType;

    /** playwright、selenium */
    private String execEngine;

    /** 测试模块ID，当类型=API,该字段为空 */
    private String scopeId;

    /** 应用名称 */
    private String appName;

    /** 负责人中文名 */
    private String owner;

    /** 负责人所在组 */
    private String org;

    /** 接口信息，json格式数据
     * 当类型为api,则对应的格式
     * @see cn.caijiajia.htestauto.dto.api.ApiInfo
     * */
    private String content;

    /** 接口信息，json格式数据，自定义的格式
     * @see cn.caijiajia.htestauto.dto.api.def.ApiDefinition
     * */
    private String apiContent;

    /** 描述 */
    private String description;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** oss存储路径，包含目录，例如：folder1/test1.json */
    private String ossFile;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
