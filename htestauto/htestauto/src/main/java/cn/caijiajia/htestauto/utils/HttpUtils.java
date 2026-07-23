package cn.caijiajia.htestauto.utils;


import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.Buffer;
import org.apache.commons.lang.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
public class HttpUtils {

    /**
     * 构建Mock请求对象
     * 该方法将HttpServletRequest对象转换为自定义的MockRequest对象
     * 处理内容包括：
     * 1. URL参数解析
     * 2. 请求头信息提取
     * 3. 请求体内容处理（支持JSON和表单数据）
     *
     * @param request HttpServletRequest对象
     * @return MockRequest 自定义的Mock请求对象
     * @throws IOException 当读取请求体内容时可能抛出IO异常
     */
    public static MockRequest buildMockRequest(HttpServletRequest request, String appName, String env, String reqBody, String method) throws IOException {
        // 创建MockRequest构建器
        MockRequest.MockRequestBuilder mockRequestBuilder = MockRequest.builder();
        
        // 处理URL和查询参数
        String requestURL = request.getRequestURL().toString();
        String queryString = request.getQueryString();
        String fullURL = queryString != null ? requestURL + "?" + queryString : requestURL;
        
        // 获取请求参数
        Map<String, String[]> parameterMap = request.getParameterMap();

        // 处理请求头信息
        Map<String, Collection<String>> headerMap = Maps.newHashMap();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            Enumeration<String> headerValues = request.getHeaders(headerName);
            List<String> values = Collections.list(headerValues);
            headerMap.put(headerName, values);
        }

        // 设置基本信息
        mockRequestBuilder
                .url(fullURL)
                .clearUrl(UrlUtil.splitPath(requestURL))
                .context(appName)
                .parameterMap(parameterMap)
                .method(method)
                .headers(headerMap)
                .appName(appName)
                .requestBody(reqBody)
                .env(env);
        
        return mockRequestBuilder.build();
    }

//    /**
//     * 构建Mock请求对象
//     * 该方法将OkHttp的Request对象转换为自定义的MockRequest对象
//     * 处理内容包括：
//     * 1. URL参数解析
//     * 2. 请求头信息提取
//     * 3. 请求体内容处理（支持JSON和表单数据）
//     *
//     * @param request OkHttp的Request对象
//     * @param appInfo 应用信息对象
//     * @return MockRequest 自定义的Mock请求对象
//     * @throws IOException 当读取请求体内容时可能抛出IO异常
//     */
//    public static MockRequest buildMockRequest(Request request, AppInfo appInfo) throws IOException {
//        // 创建MockRequest构建器
//        MockRequest.MockRequestBuilder mockRequestBuilder = MockRequest.builder();
//
//        // 处理URL和查询参数
//        HttpUrl url = request.url();
//        Set<String> parametersNames = url.queryParameterNames();
//        Map<String, String[]> parameterMap = Maps.newHashMap();
//        for (String para : parametersNames) {
//            List<String> values = url.queryParameterValues(para);
//            parameterMap.put(para, values.toArray(new String[0]));
//        }
//
//        // 处理请求头信息
//        Map<String, Collection<String>> headerMap = Maps.newHashMap();
//        Set<String> headerNames = request.headers().names();
//        for (String header : headerNames) {
//            headerMap.put(header, request.headers().values(header));
//        }
//
//        // 设置基本信息
//        mockRequestBuilder.url(url.toString())
//                .clearUrl(UrlUtil.splitPath(url.toString()))
//                .context(UrlUtil.getContextFromUrl(url.toString()))
//                .parameterMap(parameterMap)
//                .method(request.method())
//                .headers(headerMap)
//                .appName(appInfo.getAppName())
//                .env(String.valueOf(appInfo.getEnv()));
//
//        // 处理请求体内容
//        RequestBody requestBody = request.body();
//        if (("POST".equals(request.method()) || "PUT".equals(request.method())) && requestBody != null) {
//            // 获取并处理Content-Type
//            MediaType mediaType = requestBody.contentType();
//            if (mediaType == null) {
//                mediaType = MediaType.parse("application/json; charset=utf-8");
//            }
//
//            // 处理JSON格式的请求体
//            if (mediaType != null && MediaType.get("application/json").subtype().equals(mediaType.subtype())) {
//                Buffer sink = new Buffer();
//                requestBody.writeTo(sink);
//                byte[] bytes = sink.readByteArray();
//                mockRequestBuilder.requestBody(new String(bytes, StandardCharsets.UTF_8));
//                mockRequestBuilder.requestBodyRaw(RequestBody.create(mediaType, bytes));
//            }
//            // 处理表单格式的请求体
//            else if (mediaType != null && MediaType.get("application/x-www-form-urlencoded").subtype().equals(mediaType.subtype())) {
//                if (requestBody instanceof FormBody) {
//                    // 处理FormBody类型的表单数据
//                    FormBody formBody = (FormBody) requestBody;
//                    for (int i = 0; i < formBody.size(); i++) {
//                        parameterMap.put(formBody.name(i), new String[]{formBody.value(i)});
//                    }
//                } else {
//                    // 处理其他类型的表单数据
//                    Buffer sink = new Buffer();
//                    requestBody.writeTo(sink);
//                    byte[] bytes = sink.readByteArray();
//                    if (bytes.length > 0) {
//                        String formString = new String(bytes, StandardCharsets.UTF_8);
//                        String[] forms = StringUtils.split(formString, "&");
//                        for (String parameter : forms) {
//                            String[] parameterKeyValue = StringUtils.split(parameter, "=");
//                            if (parameterKeyValue.length == 1) {
//                                String paraName = URLDecoder.decode(parameterKeyValue[0], GlobalConstants.UTF_8);
//                                parameterMap.put(paraName, null);
//                            } else if (parameterKeyValue.length == 2) {
//                                String paraName = URLDecoder.decode(parameterKeyValue[0], GlobalConstants.UTF_8);
//                                String paraValue = URLDecoder.decode(parameterKeyValue[1], GlobalConstants.UTF_8);
//                                parameterMap.put(paraName, new String[]{paraValue});
//                            }
//                        }
//                    }
//                    mockRequestBuilder.requestBodyRaw(RequestBody.create(mediaType, bytes));
//                }
//            }
//        }
//        return mockRequestBuilder.build();
//    }

}
