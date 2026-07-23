package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
@Data
public class RunLogDetail {

    @Id
    private Long id;

    /** 执行记录ID */
    private Long runLogId;

    /** 前置动作ID、后置动作ID、过滤和断言ID */
    private Long relationId;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum
     * */
    private Integer type;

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
