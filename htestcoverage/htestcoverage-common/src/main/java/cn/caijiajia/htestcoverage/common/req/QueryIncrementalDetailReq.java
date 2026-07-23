package cn.caijiajia.htestcoverage.common.req;

import lombok.Data;

@Data
public class QueryIncrementalDetailReq extends PageBaseQuery {
    /**
     * 应用名
     */
    private String appName;

    /**
     * jira描述
     */
    private String jiraDesc;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建人
     */
    private String createdBy;
}
