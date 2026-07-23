package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
@Data
public class AddCaseActionReq {

    /** 类型，默认为数据源 */
    private Integer type = 1;

    private Long caseId;

    /** 类型，前置还是后置动作
     * @see cn.caijiajia.htestauto.dto.enums.CaseActionType
     * */
    private Integer category;

    private String name;

    /** 环境默认为SIT */
    private String env = "SIT";

    private Long datasourceId;

    private String content;

    /** 执行次数 */
    private Integer executeTime;

    private List<CaseActionParamDTO> inputParam;

    private List<CaseActionParamDTO> outputParam;

    /** 后置动作执行时机
     * @see cn.caijiajia.htestauto.dto.enums.PostActionTriggerEnum
     * */
    private Integer triggerMode;

    private Integer syncAfterMock;
}
