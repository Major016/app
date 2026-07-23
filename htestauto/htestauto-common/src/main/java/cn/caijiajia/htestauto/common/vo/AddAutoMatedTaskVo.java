package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/5/28 15:28
 */
@Data
public class AddAutoMatedTaskVo {

    /**
     * 执行集ID
     */
    private String tags;

    /**
     * 任务名
     */
    private String name;

    /**
     * 状态
     */
    private String status;

    /**
     * 类型
     */
    private String type;

    /**
     * 计划开始时间
     */
    private Long plannedStartTime;

    /**
     * 计划结束时间
     */
    private Long plannedEndTime;

    /**
     * 计划工时
     */
    private Float plannedManhour;

    /**
     * 任务负责人
     */
    private String actor;

    /**
     * 描述
     */
    private String description;
}
