package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author weiwenzhe
 * @date 2021/2/8
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CodeAnalysisResp {
    /**
     * 类型，SWAGGER，JAVADOC，SONAR， etc.
     */
    private String type;
    /**
     * 状态，PENDING，PROCESSING，FINISHED
     */
    private String codeAnalysisState;
    /**
     * 跳转链接
     */
    private String jumpUrl;
    /**
     * 分析时间
     */
    private LocalDateTime analysisTime;
}
