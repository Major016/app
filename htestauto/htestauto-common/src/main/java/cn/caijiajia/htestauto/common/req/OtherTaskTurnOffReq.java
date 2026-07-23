package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/31 14:50
 */
@Data
public class OtherTaskTurnOffReq {

    /**
     * 任务ID： number
     */
    private Long number;

    /**
     * 任务状态： string
     */
    private String status = "Completed";

    /** 任务实际开始时间 */
    private Long actualStartTime;

    /** 任务实际开始时间 */
    private Long actualEndTime;

    /** 任务实际工时 */
    private Float actualManhour;

    /** 任务实际进度 */
    private Integer actualProgress = 100;

    /** 任务是否激活,1-是，0-否 */
    private Integer active = 0;

    /** 更新人 */
    private String updateUser;
}
