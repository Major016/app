package cn.caijiajia.htestauto.comp;


import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.utils.HTestAutoHttpUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Map;

/**
 * 调用生产接口获取数据
 */
@Service
@Slf4j
public class HTestAutoComp {

    private static final String HTESTAUTO_SERVICE_PATH = "/htestauto";
    private static final String HTESTENGINE_SERVICE_PATH = "/htestengine";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    @Autowired
    private HttpClientTemplate clientTemplate;

    @Resource
    private Configs configs;

    public String requestProdGet(String path, Map<String, String> params) {
        String prodOpenApiUrl = buildHTestEngineUri(path);
        return clientTemplate.doGet(prodOpenApiUrl, params, null, null);
    }

    public String requestProdPost(String path, String requestBodyJson) {
        String prodOpenApiUrl = buildUri(path);
        log.info("prodOpenApiUrl: {}", prodOpenApiUrl);
        return clientTemplate.doPostJson(prodOpenApiUrl, requestBodyJson, null, null);
    }

    /**
     * 发送HTTP POST请求
     * @param url 请求URL
     * @param jsonBody JSON格式的请求体
     * @param headers 请求头
     * @return 响应字符串
     * @throws IOException 如果请求失败
     */
    public String httpPost(String url, String jsonBody, Map<String, String> headers) throws IOException {
        log.info("[htestmock] 发送POST请求 - URL: {}, Body: {}", url, jsonBody);

        String prodOpenApiUrl = buildUri(url);
        
        try {
            // 使用 HTestAutoHttpUtils 发送请求，传递请求头
            String response = HTestAutoHttpUtils.doPost(prodOpenApiUrl, jsonBody, headers);
            
            // 处理空响应
            if (StringUtils.isEmpty(response)) {
                log.warn("[htestmock] POST请求返回空响应 - URL: {}", prodOpenApiUrl);
                return "";
            }
            
            log.info("[htestmock] POST请求成功 - URL: {}, 响应: {}", prodOpenApiUrl, response);
            return response;
            
        } catch (Exception e) {
            log.error("[htestmock] POST请求异常 - URL: {}, 错误: {}", prodOpenApiUrl, e.getMessage(), e);
            throw new IOException("HTTP请求失败: " + e.getMessage(), e);
        }
    }

    private String buildUri(String path) {
        String url = configs.getProdOpenApiUrl() + HTESTAUTO_SERVICE_PATH + path;
        if (path.contains("?")) {
            url += "&r_c=" + configs.getProdOpenApiRC();
        } else {
            url += "?r_c=" + configs.getProdOpenApiRC();
        }
        return url;
    }

    private String buildHTestEngineUri(String path) {
        String url = configs.getProdOpenApiUrl() + HTESTENGINE_SERVICE_PATH + path;
        if (path.contains("?")) {
            url += "&r_c=" + configs.getProdOpenApiRC();
        } else {
            url += "?r_c=" + configs.getProdOpenApiRC();
        }
        return url;
    }
}
