package cn.caijiajia.htestauto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseSetDetail {

    @Id
    private Long id;

    /** 执行集ID */
    private Long caseSetId;

    /** 用例ID，只有单用例和流程用例 */
    private Long caseId;

    /** 是否启用  0-禁用；1-启用*/
    private Integer enable;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
