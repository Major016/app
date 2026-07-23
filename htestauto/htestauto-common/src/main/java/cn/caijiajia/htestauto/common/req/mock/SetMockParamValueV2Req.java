package cn.caijiajia.htestauto.common.req.mock;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/7 15:33
 **/
@Data
public class SetMockParamValueV2Req {

    private Long sceneId;

    private String env = "SIT";

    /** 参数key列表 */
    private List<SetMockParamValueReq> param;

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
