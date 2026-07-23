package cn.caijiajia.htestengine.dto;

import lombok.Data;

/**
 * @author hanmei
 * @description
 * @date 2025/2/18
 */
@Data
public class CoverageCollectHandleResult {

    private int totalLines = 0;
    private int coveredLines = 0;
    private int totalBranches = 0;
    private int coveredBranches = 0;
    private int totalMethods = 0;
    private int coveredMethods = 0;
    private int totalClasses = 0;
    private int coveredClasses = 0;

    private String  lineCoverage;
    private String  branchCoverage;
    private String  methodCoverage;
    private String  classCoverage;


}
