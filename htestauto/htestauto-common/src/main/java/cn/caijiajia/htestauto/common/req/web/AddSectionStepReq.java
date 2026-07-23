package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 14:03
 **/
@Data
public class AddSectionStepReq extends StepPlaceParam {


    /** 片段ID*/
    private Long sectionId;

    /** 步骤名称 */
    private String name;

    /** 实现方式：0-引用关键字、1-调用函数，2-自定义脚本 */
    private Integer type;

    /** 内置方法ID，内置函数组ID_FUNNAME，数据源ID*/
    private Long keywordId;

    /** 实现代码 */
    private String codeDetail;

    /** 断言方式：0-一般、1-传值、2-断言 */
    private Integer assertType;
}
