package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 单个应用的增量覆覆盖率计算结果对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppIncrementalBo {
    private Boolean status;
    private String statusDesc;
    private String appName;
    private String version;
    private String oldCommit;
    private String newCommit;
    private Boolean merge;

    private Integer totalLines = 0;
    private Integer totalChanges = 0;
    private Integer effectChanges = 0;
    private Integer coveredChanges = 0;
    private Integer missedChanges = 0;
    private Integer coveredRate = 0;

    private List<ClassIncrementalBo> classIncrementalBoList;
}
