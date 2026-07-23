package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2024/7/30 16:06
 */
@Data
public class QueryCaseSetRunReq extends PageBaseQuery{

    /**
     * 任务名
     */
    private String name;

    /**
     * 执行集ID
     */
    private Long caseSetId;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 制品版本
     */
    private String version;

    /**
     * 执行集类型 @see TaskTypeEnum
     */
    private List<String> typeList;

    /**
     * 执行结果 @see CaseSetRunStatusEnum
     */
    private List<Integer> statusList;
}
