package cn.caijiajia.htestcoverage.common.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncrementalCoverageReq {
    /**
     * jira的请求
     */
    private String jiraRequest;
    /**
     * 请求人
     */
    private String createdBy;
    /**
     * 需要统增量覆盖率统计的应用信息列表
     */
    private List<AppIncrementalItem> appIncrementalItemList;

    @Data
    public class AppIncrementalItem {
        /**
         * 应用名
         */
        public String appName;
        /**
         * 制品版本
         */
        public String version;
        /**
         * 比较基准版本，commitId，或者merge_base
         */
        public String oldCommit;
        /**
         * 应用git地址， prod端/bettercds/products/{env}/deployed接口提供
         */
        public String gitUrl;
        /**
         * 应用gittag， prod段/bettercds/products/{env}/deployed接口提供
         * e.g.：tdcore@release@10018
         */
        public String gitTags;
        /**
         * 是否进行覆盖率合并
         * 如10022是修复版本，
         * true，尝试合并前序的覆盖率（如10021的覆盖率）
         * false，独立统计当前制品的覆盖率，同一个制品多次部署的情况会自动合并，不同制品不合并
         */
        public Boolean merge;
    }
}
