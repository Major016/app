package cn.caijiajia.htestcoverage.domain;

import cn.caijiajia.htestcoverage.common.enums.IncrementalReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.sql.Timestamp;


/**
 * @author lingwenjian
 * @desciption: 增量覆盖率明细数据
 * @data 2020-05-04 17:20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IncrementalReportAppDetail {
    /**
     * PK
     */
    @Id
    private Long id;
    private Long requestId;
    private String appName;
    private String version;
    private IncrementalReportStatus status;
    private String oldCommit;
    private String newCommit;
    private Boolean merge;
    private Integer totalLines;
    private Integer totalChanges;
    private Integer effectChanges;
    private Integer coveredChanges;
    private Integer missedChanges;
    private Integer coveredRate;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private Timestamp createdAt;

    /**
     * 更新时间
     */
    private Timestamp updatedAt;

    /**
     * 主页保存地址；
     */
    private String indexPath;
}
