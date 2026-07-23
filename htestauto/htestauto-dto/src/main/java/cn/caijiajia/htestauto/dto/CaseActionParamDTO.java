package cn.caijiajia.htestauto.dto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/28
 * 用例的前后置动作，输入/输出参数的实际json格式
 */
@Data
public class CaseActionParamDTO {

    /** 参数名称 */
    private String paramName;

    /** 参赛值 */
    private String paramValue;

    /** 参数值的类型
     * @see cn.caijiajia.htestauto.dto.enums.ValueTypeEnum
     * */
    private Integer valueType;

    /** 参数类型为复合型参数，实际的json数据 */
    private ValueDetailDTO valueDetail;
}
