package cn.caijiajia.htestauto.common.vo.web;

import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/23 18:25
 **/
@Data
public class StepFieldVO {

    /**
     * paramKey: 参数key
     */
    private Long stepFieldId;

    /** 参数来源，0:关键字|1:函数|2:请求入口 */
    private Integer source;

    /** 参数来源id */
    private Long sourceId;

    private Long fieldId;

    private String name;

    /** 是否参数化：0-否、1-是 */
    private Integer parameterized;

    /** 参数化-否:参数值|是:参数名 */
    private String value;

    /** 参数值 */
    private String paramValue;

    /** 值的类型
     * 1-常值
     * 2-复合型
     * 3-数据库用例
     * */
    private Integer valueType;

    /** 参数值详情 */
    private ValueDetailDTO valueDetail;

    /** 参数的实际值 */
    private Object actualValue;

    /**
     * 所属步骤的-传值断言类型
     */
    private Integer assertType;

    /**
     * 步骤ID
     */
    private Long stepId;

    /**
     * 步骤名称
     */
    private String stepName;
}
