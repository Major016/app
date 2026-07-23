package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class FlowSubCase {

    @Id
    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 子用例ID */
    private Long subCaseId;

    /** 子用例的排序 */
    private Integer sort;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
