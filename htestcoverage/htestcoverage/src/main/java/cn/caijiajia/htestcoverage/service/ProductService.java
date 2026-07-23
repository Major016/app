package cn.caijiajia.htestcoverage.service;


/**
 * @author liyuhong
 * @description: 制品相关
 * @date 2020-04-20 17:23
 **/
public interface ProductService {
    String getProductDownloadUrl(String productVersionPrefix, String appName, Integer version);

}
