package cn.caijiajia.htestauto.common.vo.detail;

import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/4/18
 */
@Data
public class CaseAssertLogDetailVO {

    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseAssertTypeEnum
     * */
    private Integer type;

    /** 标题 */
    private String title;

    /** 传值名 */
    private String name;

    /** 来源
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 当传值类型为内置，则fromId为参数key */
    private String fromId;

    private String arrayLogicDetail;

    /** 运算符逻辑
     * @see cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO
     * */
    private Object operatorLogicDetail;

    /** 预期值逻辑
     * @see cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO
     * */
    private Object expectLogicDetail;

    private Integer runStatus;

    /** 排序 */
    private Integer sort;

    /** 最大超时时间 */
    private Integer timeout;

    /** 传值的实际值，或者检查点的实际值 */
    private String actualValue;

    /** 检查点，预期值的实际值 */
    private String expectActualValue;

    private Boolean success = Boolean.TRUE;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
