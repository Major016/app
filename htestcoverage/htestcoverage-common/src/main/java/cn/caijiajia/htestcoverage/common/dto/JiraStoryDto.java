package cn.caijiajia.htestcoverage.common.dto;

import cn.caijiajia.htestcoverage.common.req.JiraReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JiraStoryDto {

    /**
     * id
     */
    private Long id;

    /**
     * jira id
     */
    private String jiraId;

    /**
     * jira 描述
     */
    private String desc;

    /**
     * 需求
     */
    private JiraReq req;


    /**
     * 关联Id
     */
    private Long relationId;


    /**
     * 关联对象ID
     */
    private String relationName;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 新增标识
     */
    private Boolean addFlag;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
