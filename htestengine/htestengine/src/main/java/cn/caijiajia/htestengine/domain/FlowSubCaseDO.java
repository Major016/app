package cn.caijiajia.htestengine.domain;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class FlowSubCaseDO extends BaseDO<Long> {

    private Long caseId;

    private Long subCaseId;

    private Integer sort;

}
