package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubCaseRunLogBaseVO {

    /** 执行记录ID */
    private Long id;

    /** 执行状态 */
    private Integer runStatus;

    /** 子用例ID */
    private Long caseId;
}
