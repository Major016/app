package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/27
 */
@Data
public class CasePassValueVO {

    /** 主键ID */
    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env;

    /** 类型，1-传值；2-检查点 */
    private Integer type;

    /** 标题 */
    private String title;

    /** 名称 */
    private String name;

    /** 来源
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 实际值，从redis中获取（若有） */
    private String actualValue = "";
}
