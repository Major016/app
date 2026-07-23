package cn.caijiajia.htestauto.domain;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@Data
public class TaskCaseDO extends BaseDO<Long> {

    /** htestone上的任务编号 */
    private Long taskId;

    /** 用例ID */
    private Long caseId;

    /** 用例来源：1-新增, 2-复用
     * @see cn.caijiajia.htestauto.enums.TaskCaseSourceEnum
     * */
    private Integer source;

    private String createdBy;

    private String updatedBy;

    /**任务与用例关联状态：0-初始化, 1-待维护, 2-已维护*/
    private Integer status;
}
