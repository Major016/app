package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseApiDataVO {

    /** 用例ID */
    private Long caseId;

    /** 参数唯一key */
    private String paramKey;

    /** 参数值 */
    private String paramValue;

    /** 1-常量；2-复合型；3-db数据源 */
    private Integer valueType;

    /** 参数值为复合型时，json格式的详细数据 */
    private Object valueDetail;

    /** 参数所在位置 */
    private String in;

    /** 参数类型 */
    private String type;

    /** 参数描述 */
    private String description;

    /** 默认值 */
    private String defaultValue;

    /** 示例值 */
    private String example;

}
