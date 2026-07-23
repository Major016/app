package cn.caijiajia.htestcoverage.domain;

import cn.caijiajia.htestcoverage.common.enums.IncrementalReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IncrementalReportRequest {
    /**
     * id
     */
    @Id
    private Long id;

    /**
     * jira中reqeust的id
     */
    private String jiraRequest;

    /**
     * jira的request描述
     */
    private String jiraDesc;

    /**
     * 任务状态， INIT，PROECESSING，SUCCESS， FAILED
     */
    private IncrementalReportStatus status;

    /**
     * 原始请求参数
     */
    private String requestJson;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    private Timestamp updatedAt;

}
