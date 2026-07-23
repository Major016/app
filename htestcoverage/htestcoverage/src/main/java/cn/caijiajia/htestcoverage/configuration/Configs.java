package cn.caijiajia.htestcoverage.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.Map;

@AppConf
@Getter
public class Configs {
    /**
     * jacoco启用环境
     */
    @ConfElement(name = "htestcoverage_jacoco_env")
    private String jacocoEnv;

    /**
     * htestcoverage使用oss独立资源：alicloud/creds/htestcoverage
     */
    @ConfElement(name = "jacoco_oss_bucket_name")
    private String ossBucketName = "lattebank-htestcoverage-sit";

    @ConfElement(name = "htestcoverage_jacoco_cluster")
    private final String cluster = "ali_bj_sit_03";

    /**
     * 跨环境调用haproxy代理地址
     * {
     * "dev": "http://openapi.dev.lattebank.com/bettercds/proxy/sit03/",
     * "sit": "http://bettercds.apps01.ali-bj-sit03.shuheo.net/bettercds/proxy/sit03/",
     * "pre": "http://bettercds.apps01.ali-bj-sit03.shuheo.net/bettercds/proxy/sit03/",
     * "prod": "http://bettercds.apps01.ali-bj-sit03.shuheo.net/bettercds/proxy/sit03/"
     * }
     */
    @ConfElement(name = "htestcoverage_proxy_url")
    private Map<String, String> proxyUrl;

    /**
     * 全量覆盖率报告本地地址
     */
    @ConfElement(name = "jacoco_report_local_folder")
    private String jacocoReportLocalFolder = "/usr/local/coverage/jacoco/%s/%s/report/";

    /**
     * 增量index模版地址
     */
    @ConfElement(name  = "incremental_index_folder")
    private String incrementalIndexTemplateFolder = "/usr/local/coverage/template";

    /**
     * 增量覆盖率报告本地地址
     */
    @ConfElement(name  = "incremental_local_folder")
    private String incrementalLocalFolder = "/usr/local/coverage/incremental/%d/";

    /**
     * 本地git库地址
     */
    @ConfElement(name  = "git_local_dir")
    private String gitLocalDir = "/usr/local/coverage/git/%s/";

    /**
     * oss增量覆盖率地址
     */
    @ConfElement(name  = "incremental_oss_report_folder")
    private String incrementalOssReportFolder = "incremental/%d";

    /**
     * git账户名
     */
    @ConfElement(name  = "git_username")
    public String gitUsername ="lingwenjian";

    /**
     * git密码
     */
    @ConfElement(name  = "git_password")
    public String gitPassword ="Gundamgp0#";
}
