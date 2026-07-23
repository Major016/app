package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/10
 */
@Data
public class UpdateCaseActionReq {

    /** 名称 */
    private String name;

    /** 类型，前置还是后置动作
     * @see cn.caijiajia.htestauto.dto.enums.CaseActionType
     * */
    private Integer category;

    /** 数据源ID */
    private Long datasourceId;

    /** SQL脚本 */
    private String content;

    /** 执行次数 */
    private Integer executeTime;

    private List<CaseActionParamDTO> inputParam;

    private List<CaseActionParamDTO> outputParam;

    /** 后置动作执行时机
     * @see cn.caijiajia.htestauto.dto.enums.PostActionTriggerEnum
     * */
    private Integer triggerMode;
}
