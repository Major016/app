package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Data
public class RunLogDetail {

    @Id
    private Long id;

    /** 执行记录ID */
    private Long runLogId;

    /** 关联ID，前后置动作ID或者传值检查点ID */
    private Long relationId;

    /** 类型 */
    private Integer type;

    /** 内容详情 */
    private String content;

    /** 预留字段，oss存储路径，防止后续表数据过大，将content字段上传到oss */
    private String cloudKey;

    /** 执行结果
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     * */
    private Integer runStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
