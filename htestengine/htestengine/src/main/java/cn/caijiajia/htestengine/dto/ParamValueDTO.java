package cn.caijiajia.htestengine.dto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Data
public class ParamValueDTO {

    /** 参数名 */
    private String paramName;

    /** 参数值 */
    private String paramValue;

    /** 参数值类型，1-常量；2-复合型
     * @see cn.caijiajia.htestauto.dto.enums.ValueTypeEnum
     * */
    private Integer valueType;

    /** 计算后的实际值 */
    private Object actualValue;

    /** 复合型的参数值详情 */
    private ValueDetailResultDTO valueDetail;
}
