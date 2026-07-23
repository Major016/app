package cn.caijiajia.htestcoverage.common.resp;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IncrementalReportResp {
    private Long id;
    private String jira_desc;
    private String status;
    private String created_by;
    private String created_at;
    private String coverages;
}
