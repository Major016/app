package cn.caijiajia.htestengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssertHandleResult {

    /** 断言ID */
    private Long id;

    private String name;

    /** 传值还是检查点
     * @see cn.caijiajia.htestauto.dto.enums.CaseAssertTypeEnum
     * */
    private Integer type;

    /** 是否检查通过 */
    private Boolean result;

    /** 断言的实际运算值，或者传值的实际值 */
    private Object actualValue;

    /** 断言的预期值，实际结果 */
    private Object expectActualValue;

    /** 失败原因 */
    private String failedReason;
}
