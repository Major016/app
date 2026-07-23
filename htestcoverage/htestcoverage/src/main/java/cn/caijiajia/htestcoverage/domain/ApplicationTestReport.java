package cn.caijiajia.htestcoverage.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * @author liyuhong
 * @description: 应用版本测试报告
 * @date 2020-09-07 17:20
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationTestReport {

    /**
     * 主键
     */
    @Id
    private Long id;

    /**
     * 测试报告说明
     */
    private String reportName;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 0:逻辑删除，1：未删除
     */
    private int deleteSign;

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
     * 增量覆盖率
     */
    private String incrementCoverageRatio;

    /**
     * html生成时间
     */
    private Timestamp htmlCreatedAt;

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
