package cn.caijiajia.htestcoverage.service;

import java.io.File;

/**
 * @author lingwenjian
 * @description: service
 * @date 2023-02-07 14:23
 **/
public interface GeneralService {

    String getFullUrl(String env, String restUrl);

    void copyJacocoResource(String targetKey);

    void downlownTemplate(File destDir);

}
