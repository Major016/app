package cn.caijiajia.htestauto.dto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/2
 * 用例中传值和检查点，如果为复合型，对应的数据格式
 */
@Data
public class CaseAssertValueDetailDTO {

    /** 1-内置；2-自定义（即复合型类型）
     * @see cn.caijiajia.htestauto.dto.enums.ValueTypeEnum
     * */
    private Integer valueType;

    private String value;

    /** 复合型json格式 */
    private ValueDetailDTO valueDetail;
}
