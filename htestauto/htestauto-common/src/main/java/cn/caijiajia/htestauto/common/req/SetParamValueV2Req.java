package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/15
 */
@Data
public class SetParamValueV2Req {

    /** 用例ID */
    private Long caseId;

    private String env = "SIT";

    /** 参数key列表 */
    private List<SetParamValueReq> param;

    /** 设置的参数值 */
    private String paramValue;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.ValueTypeEnum
     * */
    private Integer valueType;

    /**
     * 步骤id
     */
    private Long stepId;
}
