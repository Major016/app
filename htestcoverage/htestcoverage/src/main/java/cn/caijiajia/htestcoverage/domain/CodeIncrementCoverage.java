package cn.caijiajia.htestcoverage.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author weiwenzhe
 * @description 代码增量覆盖率
 * @date 2020/11/19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CodeIncrementCoverage {
    @Id
    private Long id;
    private String appName;
    private String env;
    private String sourceVersion;
    private String targetVersion;
    private Long increment;
    private Long incrementCoverage;
    private BigDecimal incrementCoverageRatio;
    private Date createdAt;
    private Date updatedAt;
}
