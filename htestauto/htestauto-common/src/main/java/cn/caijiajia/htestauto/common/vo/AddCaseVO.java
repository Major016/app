package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@Data
public class AddCaseVO {

    /** htestone上的测试任务编号 */
    private Long taskId;

    //复制用例的Id，为旧Id
    private Long caseId;
    /** 类型
     * 1-单用例；2-流程用例；3-子用例
     * */
    private Integer type;

    /** 名称 */
    private String name;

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

    /** 测试模块ID */
    private String scopeId;

    /** 测试模块名称 */
    private String scopeName;

    /** 负责组 */
    private String org;

    /** 负责人 */
    private String owner;

    /** 来源，1-新增；2-复用 */
    private Integer source;

    /** htestOne 的用例类型 */
    private String testOneType;

    private String projectId;

    private String projectName;

    /**
     * 对应scopeName
     */
    private String nodePath;

    /**
     * 对应scopeId
     */
    private String nodeId;
}
