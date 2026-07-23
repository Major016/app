package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PodInfoBo {
    private String podName;

    private String podIp;
    /**
     * jacoco pod
     */
    private String podPort;
    /**
     * 制品号
     */
    private String productVersion;
    /**
     * jacoco运行状态
     */
    private boolean jacocoStatus;

}
