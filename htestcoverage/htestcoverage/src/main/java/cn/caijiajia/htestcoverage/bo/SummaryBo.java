package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: SummaryBo
 * @date 2020-09-25 19:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SummaryBo {
    /**
     * 指令覆盖率
     */
    private String instructionCounter;

    /**
     * 分支覆盖率
     */
    private String branchCounter;

    /**
     * 复杂度覆盖率
     */
    private String complexityCounter;

    /**
     * 行覆盖率
     */
    private String lineCounter;

    /**
     * 方法覆盖率
     */
    private String methodCounter;

    /**
     * 类覆盖率
     */
    private String classCounter;
}
