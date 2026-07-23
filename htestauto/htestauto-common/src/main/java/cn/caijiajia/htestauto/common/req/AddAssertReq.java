package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/3
 */
@Data
public class AddAssertReq {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env = "SIT";

    /** 标题 */
    private String title;

    /** 来源类型
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 当valueType=1，则fromId=参数key */
    private String fromId;

    private Integer timeout;

    /** 预期值 */
    private CaseAssertValueDetailDTO expectLogic;

    /** 运算符
     * 如果为内置运算符，则value的取值参考如下
     * @see cn.caijiajia.htestauto.dto.enums.InternalOperatorLogicEnum
     *
     * */
    private CaseAssertValueDetailDTO operatorLogic;
}
