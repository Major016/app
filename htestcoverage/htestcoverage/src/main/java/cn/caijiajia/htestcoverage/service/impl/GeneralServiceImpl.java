package cn.caijiajia.htestcoverage.service.impl;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.service.GeneralService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Map;

/**
 * @author liyuhong
 * @description: service
 * @date 2020-06-16 14:23
 **/
@Service
@Slf4j
public class GeneralServiceImpl implements GeneralService {
    @Autowired
    private Configs configs;

    @Autowired
    private OssService ossService;

    private final String JACOCO_RESOURCES_FOLDER = "incremental/jacoco-resources";
    private final String INCREMENTAL_TEMPLATE_FOLDER = "template/";

    /**
     * 获取跨环境调用的代理地址
     *
     * @param env
     * @param restUrl
     * @return
     */
    public String getFullUrl(String env, String restUrl) {
        Map<String, String> proxyUrlMap = getProxyUrlMap();
        String proxyUrl = proxyUrlMap.get(env);
        return proxyUrl + restUrl;
    }

    public Map<String, String> getProxyUrlMap() {
        Map<String, String> proxyUrlMap = configs.getProxyUrl();
        if (null == proxyUrlMap || proxyUrlMap.size() < 1) {
            log.error("请配置跨环境调用代理地址");
            throw new CjjServerException(500, "请配置跨环境调用代理地址");
        }
        return proxyUrlMap;
    }

    public void copyJacocoResource(String targetKey) {
        String bucket = configs.getOssBucketName();
        targetKey = "incremental/" + targetKey + "/jacoco-resources";
        ObjectListing objectKeys = ossService.listObjects(bucket, JACOCO_RESOURCES_FOLDER);
        for (OSSObjectSummary objectSummary : objectKeys.getObjectSummaries()) {
            String fromKey = objectSummary.getKey();
            String toKey = targetKey + objectSummary.getKey().substring(JACOCO_RESOURCES_FOLDER.length());
            ossService.copyObject(bucket, fromKey, bucket, toKey);
        }
    }

    public void downlownTemplate(File destDir) {
        String templateName = "incremental_coverage_report.html";
        try {
            if (!destDir.exists()) {
                FileUtils.forceMkdir(destDir);
            }
            String bucket = configs.getOssBucketName();
            File output = new File(destDir.getAbsolutePath().concat("/".concat(templateName)));
            FileUtils.copyInputStreamToFile(ossService.downloadFile(bucket, INCREMENTAL_TEMPLATE_FOLDER.concat(templateName)), output);
        } catch (Exception e) {
            log.error("[增量覆盖率]：下载html tempalte 失败，造成无法进行index.html渲染 errorMsg:{}", e.getMessage());
        }
    }

}
