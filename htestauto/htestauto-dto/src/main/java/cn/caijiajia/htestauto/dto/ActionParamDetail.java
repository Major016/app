package cn.caijiajia.htestauto.dto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/31
 */
@Data
public class ActionParamDetail extends CaseActionParamDTO {

    /** 参数的实际值 */
    private String actualValue;
}
