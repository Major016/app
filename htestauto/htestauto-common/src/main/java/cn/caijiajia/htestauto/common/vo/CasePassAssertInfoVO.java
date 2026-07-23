package cn.caijiajia.htestauto.common.vo;

import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/2
 * 用例传值和检查点，基本信息
 */
@Data
public class CasePassAssertInfoVO {

    /** ID */
    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env;

    /** 标题 */
    private String title;

    /** 名称 */
    private String name;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseAssertTypeEnum
     * */
    private Integer type;

    /** 来源ID
     * 当类型=传值，且运算符为内置-传值，则fromId = 参数key
     * */
    private String fromId;

    /** 来源类型
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** value */
    private String value;

    /** 传值名或预期值 */
    private String nameOrExpect;

    /** 运算符详情 */
    private CaseAssertValueDetailDTO operatorLogicDetail;

    /** 预期值详情，只有检查点才有该值 */
    private CaseAssertValueDetailDTO expectLogicDetail;

    private Integer sort;

    private Integer timeout;
}
