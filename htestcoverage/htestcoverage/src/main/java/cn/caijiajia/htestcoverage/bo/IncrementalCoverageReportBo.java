package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncrementalCoverageReportBo {
    private String story;
    private String createdBy;
    private String createdAt;

    private List<AppIncrementalBo> appIncrementalBoList;
}
