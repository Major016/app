package cn.caijiajia.htestauto.domain;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/9/29 17:35
 **/
@Data
public class CaseInfoTaskStatusDO extends CaseInfoDO{

    /**
     * 任务与用例关联状态：0-初始化, 1-待维护, 2-已维护
     */
    private Integer taskCaseStatus;
}
