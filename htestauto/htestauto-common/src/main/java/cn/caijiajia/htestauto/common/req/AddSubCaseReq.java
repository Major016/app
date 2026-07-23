package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Data
public class AddSubCaseReq {

    /** 用例名称 */
    private String name;

    /** 测试对象类型 */
    private Integer entityType;

    /** 测试对象所属应用 */
    private String entityApp;

    /** 测试对象ID，apiId或者数据源ID */
    private String entityId;

    /** 接口版本 */
    private String entityVersion;

    /** 请求入口ID */
    private Long entryId;

    /** 描述 */
    private String description;

    /** 浏览器模式：PRIVATE-独占, REUSE-复用 */
    private String browserMode;
}
