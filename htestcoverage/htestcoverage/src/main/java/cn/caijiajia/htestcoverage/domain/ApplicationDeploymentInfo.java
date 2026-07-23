package cn.caijiajia.htestcoverage.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * @author liyuhong
 * @description: 应用当前部署信息表
 * @date 2020-07-10 14:23
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationDeploymentInfo {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 应用名
     */
    private String appName;

    /**
     * jenkins构建id
     */
    private Integer jenkinsBuildNum;

    /**
     * 发布流水线code
     */
    private String deploymentPipelineCode;

    /**
     * 制品版本
     */
    private Integer productVersion;

    /**
     * 制品名
     */
    private String productName;

    /**
     * 部署的集群
     */
    private String cluster;

    /**
     * 部署组
     */
    private String group;

    /**
     * 所属环境
     */
    private String env;

    /**
     * 所属vpc
     */
    private String vpc;


    /**
     * 是否为微环境
     */
    private Boolean isMicroEnv;

    /**
     * 部署说明
     */
    private String deployDesc;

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
