package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/25
 */
@Data
public class SetParamValueReq {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env = "SIT";

    /** 参数key */
    private String paramKey;

    /** 参数值 */
    private String paramValue;

    /** 复合型参数的json格式 */
    private ValueDetailDTO valueDetail;

    /**
     * 父节点key
     */
    private String parentKey;
    /**
     * 添加item时的时间戳
     */
    private Long paramSeq;

    /**
     * 步骤id
     */
    private Long stepId;

}
