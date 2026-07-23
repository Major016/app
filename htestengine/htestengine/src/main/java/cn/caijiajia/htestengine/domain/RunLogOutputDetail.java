package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/15 16:16
 **/

@Data
public class RunLogOutputDetail {

    @Id
    private Long id;

    /** run_log_detail主键ID */
    private Long runLogDetailId;

    /** 执行记录ID */
    private Long runLogId;

    /** 步骤ID */
    private Long relationId;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum
     * */
    private Integer type;

    private String name;

    /** 预留字段，oss存储路径，防止后续表数据过大，将content字段上传到oss */
    private String cloudKey;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
