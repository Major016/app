package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestengine.exception.HTestEngineException;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author chenxiao
 * @date 2024/2/2
 */
public class HttpClientUtils {

    private HttpClientUtils() {}

    private static final Logger log = LoggerFactory.getLogger(HttpClientUtils.class);

    private static final String LOG_TEMPLATE = "http请求出错, response_code:%s, message:%s, response_body:%s";

    /** 默认content-type */
    private static final String DEFAULT_CONTENT_TYPE = "application/json;charset=utf-8";

    private static final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build();

    public static Response basicRequest(Request request) throws IOException {
        return httpClient.newCall(request).execute();
    }

    public static Response request(String host, String path, String method, Map<String, String> headers,
                                   Map<String, String> queryParam, String body) throws IOException {
        Request request = buildHttpRequest(host, path, method, headers, queryParam, body);
        return basicRequest(request);
    }

    public static Request buildHttpRequest(String host, String path, String method, Map<String, String> headers,
                                           Map<String, String> queryParam, String body) {
        if (StringUtils.isEmpty(host)) {
            return null;
        }
        if (StringUtils.isNotEmpty(path)) {
            host += path;
        }
        HttpUrl.Builder httpUrlBuilder = Objects.requireNonNull(HttpUrl.parse(host)).newBuilder();
        setQueryParam(httpUrlBuilder, queryParam);
        Request.Builder requestBuilder = new Request.Builder().url(httpUrlBuilder.build());
        setHeader(requestBuilder, headers);
        String contentType = DEFAULT_CONTENT_TYPE;
        if (headers.containsKey("Content-Type")) {
            contentType = headers.get("Content-Type");
        }
        MediaType mediaType = MediaType.parse(contentType);

        if (StringUtils.isEmpty(body)) {
            body = "{}";
        }
        Request request = requestBuilder.get().build();
        if (HttpMethod.POST.name().equals(method)) {
            request = requestBuilder.post(RequestBody.create(mediaType, body)).build();
        } else if (HttpMethod.PUT.name().equals(method)) {
            request = requestBuilder.put(RequestBody.create(mediaType, body)).build();
        } else if (HttpMethod.DELETE.name().equals(method)) {
            request = requestBuilder.delete(RequestBody.create(mediaType, body)).build();
        } else if (HttpMethod.PATCH.name().equals(method)) {
            request = requestBuilder.patch(RequestBody.create(mediaType, body)).build();
        }
        return request;
    }


    public static String doGet(String url, Map<String, String> params, Map<String, String> headers) {
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        setQueryParam(httpBuilder, params);
        return doGet(url, httpBuilder, headers);
    }

    private static String doGet(String url, HttpUrl.Builder httpBuilder, Map<String, String> headers) {
        Request.Builder requestBuilder = new Request.Builder().url(httpBuilder.build());
        setHeader(requestBuilder, headers);
        try {
            Response response = httpClient.newCall(requestBuilder.build()).execute();
            if (response.code() != HttpStatus.SC_OK && response.code() != HttpStatus.SC_NO_CONTENT && response.code() != HttpStatus.SC_CREATED) {
                String format = String.format(LOG_TEMPLATE, response.code(), response.message(), response.body() == null ? "empty" : response.body().toString());
                log.error(format);
            }
            return Objects.requireNonNull(response.body()).string();
        } catch (IOException e) {
            log.error("get请求出错url={},错误信息={}", url, e.getMessage());
        }
        return "";
    }

    public static String doPostJson(String url, Map<String, String> params, Map<String, String> headers, String body) {
        return doPost(url, params, headers, body, DEFAULT_CONTENT_TYPE);
    }

    public static String doPutJson(String url, Map<String, String> params, Map<String, String> headers, String body) {
        return doPut(url, params, headers, body, DEFAULT_CONTENT_TYPE);
    }

    public static String doDelete(String url, Map<String, String> params, Map<String, String> headers) {
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        setQueryParam(httpBuilder, params);
        Request.Builder requestBuilder = new Request.Builder().url(httpBuilder.build());
        setHeader(requestBuilder, headers);
        try {
            Response response = httpClient.newCall(requestBuilder.delete().build()).execute();
            if (response.code() != HttpStatus.SC_OK && response.code() != HttpStatus.SC_NO_CONTENT && response.code() != HttpStatus.SC_CREATED) {
                String format = String.format(LOG_TEMPLATE, response.code(), response.message(), response.body());
                log.error(format);
            }
            return Objects.requireNonNull(response.body()).string();
        } catch (IOException e) {
            log.error("请求出错url={},错误信息={}", url, e.getMessage());
        }
        return "";
    }

    private static String doPut(String url, Map<String, String> params, Map<String, String> headers, String body, String contentType) {
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        setQueryParam(httpBuilder, params);

        MediaType mediaType = MediaType.parse(contentType);
        Request.Builder requestBuilder = new Request.Builder().url(httpBuilder.build());
        setHeader(requestBuilder, headers);
        try {
            Response response = httpClient.newCall(requestBuilder.put(RequestBody.create(mediaType, body)).build()).execute();
            if (response.code() != HttpStatus.SC_OK && response.code() != HttpStatus.SC_NO_CONTENT && response.code() != HttpStatus.SC_CREATED) {
                String format = String.format(LOG_TEMPLATE, response.code(), response.message(), response.body());
                log.error(format);
            }
            return Objects.requireNonNull(response.body()).string();
        } catch (IOException e) {
            log.error("put请求出错,url={},body={},错误信息={}", url, body, e.getMessage());
        }
        return "";
    }

    public static String doUploadFile(String methodName, String url, Map<String, String> headers, File file) {
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        Request.Builder requestBuilder = new Request.Builder().url(httpBuilder.build());
        setHeader(requestBuilder, headers);
        try {
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", file.getName(),
                            RequestBody.create(MediaType.parse("multipart/form-data"), file))
                    .build();
            Response response;
            if ("PUT".equalsIgnoreCase(methodName)) {
                response = httpClient.newCall(requestBuilder.put(requestBody).build()).execute();
            } else {
                response = httpClient.newCall(requestBuilder.post(requestBody).build()).execute();
            }
            return Objects.requireNonNull(response.body()).string();
        } catch (IOException e) {
            log.error("上传文件出错,url={},错误信息={}", url, e.getMessage());
        }
        return "";
    }

    private static String doPost(String url, Map<String, String> params, Map<String, String> headers, String body, String contentType) {
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        setQueryParam(httpBuilder, params);

        MediaType mediaType = MediaType.parse(contentType);
        Request.Builder requestBuilder = new Request.Builder().url(httpBuilder.build());
        setHeader(requestBuilder, headers);
        try {
            Response response = httpClient.newCall(requestBuilder.post(RequestBody.create(mediaType, body)).build()).execute();
            if (response.code() != HttpStatus.SC_OK && response.code() != HttpStatus.SC_NO_CONTENT && response.code() != HttpStatus.SC_CREATED) {
                String format = String.format(LOG_TEMPLATE, response.code(), response.message(), response.body());
                log.error(format);
                throw new HTestEngineException(format);
            }
            return Objects.requireNonNull(response.body()).string();
        } catch (Exception e) {
            log.error("post请求出错,url={},body={},错误信息={}", url, body, e.getMessage());
            throw new HTestEngineException(String.format("post请求出错,url=%s,body=%s",url,body)+e.getMessage());
        }
//        return "";
    }

    private static void setHeader(Request.Builder requestBuilder, Map<String, String> headers) {
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<String, String> entry: headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    private static void setQueryParam(HttpUrl.Builder httpUrlBuilder, Map<String, String> params) {
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String> entry: params.entrySet()) {
                httpUrlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }
    }
}
