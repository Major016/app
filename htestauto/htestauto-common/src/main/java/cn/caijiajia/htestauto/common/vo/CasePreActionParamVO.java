package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CasePreActionParamVO {

    /** 该字段没有意义，兼容前端 */
    private String uniKey;

    /** 前置动作ID */
    private Long id;

    /** 前置动作名称 */
    private String name;

    /** 动作唯一key */
    private String actionKey;

    /** 参数名 */
    private String paramName;

    /** 1-输入；2-输出 */
    private Integer paramType;

    /** 参数值 */
    private Object paramValue;
}
