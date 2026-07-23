package cn.caijiajia.htestauto.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author chenjincheng
 * @date 2025/7/30
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UpdateCaseNodeReq extends UpdateCaseProjectReq {

    private Long caseId;

    /**
     * 对应scopeName
     */
    private String nodePath;

    /**
     * 对应scopeId
     */
    private String nodeId;
}
