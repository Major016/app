package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/28
 * 前置动作信息，编辑复合型参数时引用
 */
@Data
public class CasePreActionVO {

    /** 该字段没有意义，兼容前端框架 */
    private String uniKey;

    private Long id;

    private Long caseId;

    private String env;

    private String name;

    private String paramName;

    /** 类型，1-数据源 */
    private Integer type;

    private Integer paramType;

    /** 动作唯一key */
    private String actionKey;

    /** 动作类型，1-前置动作；2-后置动作
     * */
    private Integer category;

    private List<CasePreActionParamVO> children;
}
