package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
@Data
public class CaseDataAssert {

    @Id
    private Long id;

    private Long caseId;

    private String env;

    /** 类型，1-传值；2-检查点 */
    private Integer type;

    private String title;

    /** 传值名 */
    private String name;

    /** 来源类型
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 当为body检查点，fromId=参数key */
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

//    private String operator;
}
