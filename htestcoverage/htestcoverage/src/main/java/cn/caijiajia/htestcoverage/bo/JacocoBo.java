package cn.caijiajia.htestcoverage.bo;

//import cn.caijiajia.htestcoverage.common.resp.ProductResp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco apps
 * @date 2020-09-16 14:03
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoBo {

    private List<ApplicationInfo> jacocoApps;

    /**
     * 是否计算summary
     */
    private boolean computeSummary;

    /**
     * 是否上传覆盖率html报告到oss
     */
    private boolean uploadHtmlToOss;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ApplicationInfo {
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
        private Integer version;

        /**
         * 制品名
         */
        private String productName;

        /**
         * 部署的集群
         */
        private String cluster;

        /**
         * 所属环境
         * e.g.sit
         */
        private String env;

        /**
         * 是否合并前序exec
         */
        private Boolean merge;

        /**
         * git 制品信息
         * e.g.tdcore@release@10018
         */
        private String gitTags;

        /**
         * git url地址
         * e.g.http://gitlab.caijj.net/yanfaerbu/xianshanghuoke/tdcore.git
         */
        private String gitUrl;
    }
}
