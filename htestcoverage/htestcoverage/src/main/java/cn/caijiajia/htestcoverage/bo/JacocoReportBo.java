package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jacoco.core.data.SessionInfo;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco report bo
 * @date 2020-09-10 17:04
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoReportBo {
    private List<JacocoPackageBo> packages;

    private List<SessionInfo> sessionInfo;

    /**
     * 应用名
     */
    private String name;

    /**
     * Summary
     */
    private List<JacocoCounterBo> counter;
}
