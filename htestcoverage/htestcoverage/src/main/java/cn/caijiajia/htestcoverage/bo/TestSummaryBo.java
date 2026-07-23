package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: TestSummaryBo
 * @date 2020-09-25 16:39
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestSummaryBo {
    private String appName;

    private Integer version;

    private String reportName;

    private String execFile;

    private String createdBy;
    /**
     * 上传report html folder到oss
     */
    private Boolean uploadHtmlToOss = false;

    private Boolean merge = false;
}
