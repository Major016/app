package cn.caijiajia.htestengine.dto.execute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author chenxiao
 * @date 2024/2/2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteMetaDTO {

    /** 任务ID */
    private Long taskId;

    /** 用例ID */
    private Long caseId;

    /** 环境，DEV/SIT */
    private String env;

    /** 流程用例运行模式 */
    private Integer flowCaseMode;

    /** 执行记录ID */
    private Long runLogId;

    /**
     * 用例所属实体类型
     * @see cn.caijiajia.htestauto.dto.enums.EntityTypeEnum
     */
    private Integer caseEntityType;

    /**
     * 用例入口ID
     */
    private Long entryId;

    /**
     * 需要自动生成用例的ID
     */
    private Long generateId;

}
