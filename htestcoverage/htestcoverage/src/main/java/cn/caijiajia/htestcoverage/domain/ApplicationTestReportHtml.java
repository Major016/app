package cn.caijiajia.htestcoverage.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * @author liyuhong
 * @description: 应用生成明细报告时间表
 * @date 2020-10-10 17:20
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationTestReportHtml {

    /**
     * 主键
     */
    @Id
    private Long id;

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
