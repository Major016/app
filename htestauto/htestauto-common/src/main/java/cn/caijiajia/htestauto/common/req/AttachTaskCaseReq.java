package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@Data
public class AttachTaskCaseReq {

    /** 任务ID */
    private Long taskId;

    /** 用例ID集合 */
    private List<CaseBaseReq> caseBases;

    /** 来源，1-新增；2-复用 */
    private Integer source;

}
