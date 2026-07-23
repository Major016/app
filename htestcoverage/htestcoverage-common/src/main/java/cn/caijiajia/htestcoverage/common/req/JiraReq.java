package cn.caijiajia.htestcoverage.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: jira信息
 * @date 2020-04-09 17:20
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JiraReq {

    /**
     * jira id
     */
    private String jiraId;

    /**
     * jira 描述
     */
    private String desc;

    /**
     * 法务相关
     */
    private Boolean isLegal;


    /**
     * 信息安全相关
     */
    private Boolean isSecurity;


    /**
     * jira-project id
     */
    private String projectId;


    /**
     * jira-project 描述信息
     */
    private String projectInfo;
}
