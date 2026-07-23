package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Data
public class TaskCase {

    @Id
    private Long id;

    /** htestone上的任务编号 */
    private Long taskId;

    /** 用例ID */
    private Long caseId;

    /** 用例来源：1-新增, 2-复用 */
    private Integer source;

    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
