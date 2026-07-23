package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.vo.web.ConfFieldVO;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 19:09
 **/
@Data
public class EditSectionStepReq {

    /** 步骤名称 */
    private String name;

    /** 状态：0-禁用、1-启用 */
    private Integer status;

    /** 实现方式：0-引用关键字、1-调用函数，2-自定义脚本 */
    private Integer type=0;

    private String keyword;

    private Long keywordId;

    /** 实现代码 */
    private String codeDetail;

    private String description;

    private Integer confirmFlag=0;


    //private List<EditStepFieldReq> inputParam;

    private StepFieldSwitchRelation relations;

    /** 断言方式：0-一般、1-传值、2-断言 */
    private Integer assertType;

}
