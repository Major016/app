package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Data
public class CaseDataAssert {

    @Id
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
    private String operatorLogicDetail;

    /** 预期值逻辑
     * @see cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO
     * */
    private String expectLogicDetail;

    /** 排序 */
    private Integer sort;

    /** 最大超时时间 */
    private Integer timeout;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
