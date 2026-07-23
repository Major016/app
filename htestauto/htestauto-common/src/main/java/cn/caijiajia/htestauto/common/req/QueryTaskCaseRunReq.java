package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/27
 */
@Data
public class QueryTaskCaseRunReq extends PageBaseQuery{

    /** 任务ID */
    private Long taskId;

    /** 用例ID或名称，模糊搜索 */
    private String name;

    /** 用例类型 */
    private List<Integer> caseTypeList;

    /** 执行环境 */
    private List<String> runEnvList;

    /** 执行状态 */
    private List<Integer> runStatusList;
}
