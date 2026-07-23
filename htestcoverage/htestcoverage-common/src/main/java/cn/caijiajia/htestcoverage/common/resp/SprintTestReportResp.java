package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * @author liyuhong
 * @description: 应用sprint报告
 * @date 2020-09-25 16:22
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SprintTestReportResp {

    /**
     * 主键
     */
    private Long id;

    /**
     * 测试报告名
     */
    private String reportName;

    /**
     * 测试报告描述
     */
    private String reportDesc;

    /**
     * 0:逻辑删除，1：未删除
     */
    private int deleteSign;

    /**
     * 应用名
     */
    private String appName;

    /**
     *  制品版本
     */
    private String version;

    /**
     * 指令覆盖率
     */
    private String instructionCounter;

    /**
     * 分支覆盖率
     */
    private String branchCounter;

    /**
     * 复杂度覆盖率
     */
    private String complexityCounter;

    /**
     * 行覆盖率
     */
    private String lineCounter;

    /**
     * 方法覆盖率
     */
    private String methodCounter;

    /**
     * 类覆盖率
     */
    private String classCounter;

    /**
     * report,coverage,auto-test
     */
    private String type;

    /**
     * 测试报告id
     */
    private Long reportId;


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
}
