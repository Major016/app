package cn.caijiajia.htestauto.domain;

import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class CaseRunStep {

    @Id
    private Long id;

    /** 执行记录ID */
    private Long runLogId;

    /** 步骤类型
     * @see RunStepEnum
     * */
    private Integer type;

    /** 执行状态
     * @see RunStatusEnum
     * */
    private Integer runStatus;

    /** 执行耗时 */
    private Long runDuration;

    /** 执行开始时间，ms */
    private Long runStart;

    /** 执行结束时间，ms */
    private Long runEnd;

    /** 执行结果描述 */
    private String runResult;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
