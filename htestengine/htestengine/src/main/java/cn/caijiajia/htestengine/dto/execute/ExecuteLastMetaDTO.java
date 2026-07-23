package cn.caijiajia.htestengine.dto.execute;

import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * @author chenjincheng
 * @date 2025/02/14
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ExecuteLastMetaDTO extends ExecuteMetaDTO{

    /**
     * 是否最后一个流程子用例
     */
    private Boolean isFlowSubCaseLast;

    /**
     * AI用例请求头中UUID
     */
    private String fuzzingId;

    /**
     * 覆盖率不达标后继续生成用例最大次数
     */
    private Integer agentLoopMaxNum;

}
