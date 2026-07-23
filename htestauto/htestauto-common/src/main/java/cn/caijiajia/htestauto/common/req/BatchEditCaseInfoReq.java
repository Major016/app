package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2024/7/11
 */
@Data
public class BatchEditCaseInfoReq {

    /** 用例ID */
    private List<Long> ids;

    private Long taskId;

    /** 状态：0-初始化, 1-待维护, 2-已维护, 3-废弃 */
    private Integer status;

    /** 开关，是否更新用例状态 */
    private Integer updateSwitch = 1;

}
