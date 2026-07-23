package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/10
 */
@Data
public class CopyParamValueReq {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env = "SIT";

    /** 源参数key */
    private String sourceParamKey;

    /** 目标参数key */
    private String targetParamKey;
}
