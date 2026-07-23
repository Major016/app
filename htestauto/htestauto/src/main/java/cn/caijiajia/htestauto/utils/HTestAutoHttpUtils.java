package cn.caijiajia.htestauto.utils;

import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang.StringUtils;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class HTestAutoHttpUtils {

    private static final OkHttpClient okHttpClient = getOkHttpClient();

    private static OkHttpClient getOkHttpClient() {
        ConnectionPool cp = new ConnectionPool(15, 30, TimeUnit.SECONDS);
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        return builder.connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .connectionPool(cp)
                .build();
    }

    public static String doPost(String url, String jsonStringBody) {
        return doPost(url, jsonStringBody, null);
    }

    public static String doPost(String url, String jsonStringBody, java.util.Map<String, String> headers) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }

        // 使用更明确的JSON媒体类型
        MediaType jsonMediaType = MediaType.parse("application/json; charset=utf-8");

        // 构建请求体
        RequestBody requestBody = RequestBody.create(jsonMediaType, jsonStringBody);

        // 构建请求
        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .post(requestBody);

        // 添加请求头
        if (headers != null && !headers.isEmpty()) {
            for (java.util.Map.Entry<String, String> header : headers.entrySet()) {
                requestBuilder.addHeader(header.getKey(), header.getValue());
            }
        }

        Request request = requestBuilder.build();
        return execute(request);
    }

    private static String execute(Request okRequest) {
        String url = okRequest.url().toString();
        Response response = null;
        try {
            Call call = okHttpClient.newCall(okRequest);
            response = call.execute();
            if (response.isSuccessful()) {
                return response.body().string();
            } else {
                return "";
            }
        } catch (IOException e) {
            HttpClientException httpClientException = new HttpClientException("Http client call error.uri:" + url, e, url);
            String urlExcludeParamters = url;
            if (StringUtils.isNotEmpty(url)) {
                urlExcludeParamters = url.split("\\?")[0];
            }
            httpClientException.setRootUrl(urlExcludeParamters);
            throw httpClientException;
        } finally {
            if (response != null) {
                try {
                    response.close();
                } catch (Exception e) {
                    log.error("Close httpResponse error.", e);
                }
            }
        }
    }

}
