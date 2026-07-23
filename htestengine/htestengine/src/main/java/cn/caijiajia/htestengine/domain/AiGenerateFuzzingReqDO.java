package cn.caijiajia.htestengine.domain;


import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class AiGenerateFuzzingReqDO {

    @Id
    private Long id;
    /**
     * 任务id
     */
    private Long taskId;

    /**
     * 状态 DEFAULT '1' COMMENT '类型：0-已使用、1-待使用',
     */
    private Integer status;

    /**
     * 请求内容
     */
    private String reqContent;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** caseId */
    private Long caseId;

    /** X-CaseId */
    private String fuzzingId;

    /** 上一个用例id */
    private Long lastId;

    /** 合并exec_id */
    //private String mergeFuzzingId;

    /** 执行日志id */
    private Long runLogId;

    /** 行覆盖率 */
    private String  lineCoverage;

}
