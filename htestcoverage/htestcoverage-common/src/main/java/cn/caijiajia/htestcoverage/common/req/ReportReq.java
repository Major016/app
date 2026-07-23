package cn.caijiajia.htestcoverage.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: 测试覆盖率相关req
 * @date 2020-09-28 11:33
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReportReq {

    private String appName;

    /**
     * 生成覆盖率报告时传，app的制品号
     */
    private Integer version;

    /**
     * 合并多个版本报告时必传 多个','分割 eg:100001,100002
     */
    private String versions;

    /**
     * 合并报告时必传
     */
    private String reportName;

    /**
     * 合并报告时候可传
     */
    private String reportDesc;

    /**
     * 类型 report/coverage/auto-test
     */
    private String type;

    /**
     * 测试报告
     */
    private Long reportId;

    /**
     * 合并前序report
     */
    private boolean merge;

}
