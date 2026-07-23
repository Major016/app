package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@Data
public class CaseBaseReq {

    private Long caseId;

    /** 一站式用例类型
     * automated_single_*  1
     * automated_*  2
     * manual
     * */
    private Integer type;

    /** 负责人 */
    private String owner;

    /** 负责组 */
    private String org;

    /** 性质，1-正例，2-反例 */
    private String name;

    /** 测试模块ID */
    private String scopeId;

    /** 测试模块名称 */
    private String scopeName;

    /** 性质，1-正例，2-反例 */
    private Integer nature;

    /** 用例用途。
     * 1-功能测试, 2-冒烟测试, 3-验收测试, 4-UED验收, 5-性能测试, 6-安全测试, 7-验证测试, 8-冒烟&验证
     * */
    private Integer purpose;

    /** 优先级，P0/P1 */
    private String priority;

    /** 描述 */
    private String description;

    /** htestOne 的用例类型 */
    private String testOneType;

    private String projectId;

    private String projectName;

    private String nodePath;

    private String nodeId;
}
