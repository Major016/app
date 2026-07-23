package cn.caijiajia.htestcoverage.service.impl;

import cn.caijiajia.htestcoverage.enums.ErrorResponseEnum;
import cn.caijiajia.htestcoverage.service.ProductService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author lingwenjian
 * @description: 获取制品信息
 * @date 2020-04-20 17:23
 **/
@Service
@Slf4j
public class ProductServiceImpl implements ProductService {
    /**
     * nexus制品下载路径
     */
    private static final String NEXUS_RELATIVE_PRODUCT_PATH = "/cn/caijiajia/%s/%s/%s-%s.%s";

    public String getProductDownloadUrl(String productVersionPrefix, String appName, Integer version) {
        String downloadPath = "http://registry.caijj.net/repository/service-repo-releases";
        String packageType = "jar";
        if (productVersionPrefix == null) {
            throw new CjjServerException(ErrorResponseEnum.PRODUCT_REPO_CONFIG_NOT_FOUND.getCode(), ErrorResponseEnum.PRODUCT_REPO_CONFIG_NOT_FOUND.getMessage());
        }
        String productVersion = StringUtils.join(productVersionPrefix, version);
        return String.format(downloadPath.concat(NEXUS_RELATIVE_PRODUCT_PATH), appName, productVersion, appName, productVersion, packageType);
    }

}
