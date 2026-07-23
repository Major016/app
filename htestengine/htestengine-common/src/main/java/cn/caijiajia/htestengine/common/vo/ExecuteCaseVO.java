package cn.caijiajia.htestengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteCaseVO {

    /** 任务ID */
    private Long taskId;

    /** 用例ID集合 */
    private List<Long> caseIds;

    /** 环境，DEV/SIT */
    private String env;

    /** 流程用例运行模式 */
    private Integer flowCaseMode;

    /** 执行记录ID */
    private Long runLogId;

    /** 流程用例下的子用例 */
    private List<ExecuteCaseVO> subCases;
}
