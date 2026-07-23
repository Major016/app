package cn.caijiajia.htestengine.domain;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class CaseInfoDO extends BaseDO<Long> {

    /** 名称 */
    private String name;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseTypeEnum
     * */
    private Integer type;

    /** 性质，1-正例，2-反例 */
    private Integer nature;

    /** 用例用途。
     * 1-功能测试, 2-冒烟测试, 3-验收测试, 4-UED验收, 5-性能测试, 6-安全测试, 7-验证测试, 8-冒烟&验证
     * */
    private Integer purpose;

    /** 优先级，P0/P1 */
    private String priority;

    /** 状态：1-待维护, 2-已维护, 3-废弃 */
    private Integer status;

    /** 描述 */
    private String description;

    /** 测试模块ID */
    private String scopeId;

    /** 测试模块名称 */
    private String scopeName;

    /** 被测对象类型：1-接口, 2-数据库, 3-WEB端UI
     * */
    private Integer entityType;

    /** 接口ID或者数据库ID */
    private String entityId;

    /** 接口版本，例如：v1.0 */
    private String entityVersion;

    /** 被测对象所属应用 */
    private String entityApp;

    /** 请求入口ID */
    private Long entryId;

    /** 负责组 */
    private String org;

    /** 负责人 */
    private String owner;

    private String env;

    private String createdBy;

    private String updatedBy;

}
