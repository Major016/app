package cn.caijiajia.htestauto.utils;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.dto.enums.MockReqSourceEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 响应体规则解析器
 * 支持以下替换规则：
 * 1. $PATH{index} - 获取URL路径中的特定部分
 * 2. $HEADER{key} - 获取请求头中的值
 * 3. $QUERY{key} - 获取URL查询参数
 * 4. $BODY{path} - 获取请求体中的值（支持JSON和普通字符串）
 */
@Slf4j
public class MatchBodyRuleParser {

    // 正则表达式模式定义
    private static final Pattern REQ_PATH_RULE_PATTERN = Pattern.compile("\\$PATH\\(([^)]*)\\)");
    private static final Pattern REQ_HEADER_RULE_PATTERN = Pattern.compile("\\$HEADER\\(([^)]*)\\)");
    private static final Pattern REQ_QUERY_RULE_PATTERN = Pattern.compile("\\$QUERY\\(([^)]*)\\)");
    private static final Pattern REQ_BODY_RULE_PATTERN = Pattern.compile("\\$BODY\\(([^)]*)\\)");

    /**
     * 解析响应体中的替换规则并收集匹配结果
     *
     * @param respBody 响应体字符串
     * @param request 模拟请求对象
     * @return 包含匹配结果的Map，key为原始表达式，value为匹配到的值
     * @throws RuntimeException 当解析过程中发生错误时抛出
     */
    public static Map<String, Object> parser(String respBody, MockRespRequest request, AppInfo appInfo, String sourceType) {
        if (StringUtils.isBlank(respBody)) {
            return new HashMap<>();
        }

        Map<String, Object> resultMap = new HashMap<>();
        try {
            // 1. 处理请求路径
            collectMatches(respBody, REQ_PATH_RULE_PATTERN, key -> {
                try {
                    String clearUrl = request.getClearUrl();
                    if (StringUtils.isBlank(clearUrl)) {
                        log.warn("清除后的URL为空");
                        return "";
                    }
                    if (!clearUrl.startsWith("/")) {
                        clearUrl = "/" + clearUrl;
                    }
                    String[] pathParts = clearUrl.split("/");
                    int index = Integer.parseInt(key);
                    // fix生产环境的请求路径
                    if (appInfo.getEnv().equals(Env.prod) && MockReqSourceEnum.FEIGN.getType().equals(sourceType)) {
                        index = index + 8;
                    } else if (MockReqSourceEnum.GATEWAY.getType().equals(sourceType)) {
                        index = index + 6;
                    }
                    return index >= 0 && index < pathParts.length ? pathParts[index] : "";
                } catch (NumberFormatException e) {
                    log.error("无效的路径索引: {}", key);
                    return "";
                }
            }, resultMap);

            // 2. 处理请求头
            collectMatches(respBody, REQ_HEADER_RULE_PATTERN, key -> {
                if (request.getHeaders() == null) {
                    log.warn("请求头为空");
                    return "";
                }
                return request.getHeaders().getOrDefault(key, "");
            }, resultMap);

            // 3. 处理请求参数
            collectMatches(respBody, REQ_QUERY_RULE_PATTERN, key -> {
                if (request.getParameterMap() == null) {
                    log.warn("参数映射为空");
                    return "";
                }
                String[] values = request.getParameterMap().get(key);
                return values != null && values.length > 0 ? values[0] : "";
            }, resultMap);

            // 4. 处理请求体
            collectMatches(respBody, REQ_BODY_RULE_PATTERN, path -> {
                String requestBody = request.getRequestBody();
                if (StringUtils.isBlank(requestBody)) {
                    log.warn("请求体为空");
                    return "";
                }

                if (StringUtils.isBlank(path)) {
                    return requestBody;
                }

                try {
                    JSONObject body = JSONObject.parseObject(requestBody);
                    try {
                        Object value = JsonPath.read(body, "$." + path);
                        return value != null ? value : "";
                    } catch (com.jayway.jsonpath.PathNotFoundException e) {
                        log.error("路径在请求体中不存在，返回错误信息");
                        return "路径在请求体中不存在，返回错误信息";
                    } catch (Exception e) {
                        log.debug("解析 JSONPath 时发生异常", e);
                        return "";
                    }
                } catch (Exception e) {
                    log.debug("请求体不是 JSON 格式，返回原始内容");
                    return requestBody;
                }
            }, resultMap);

            return resultMap;
        } catch (Exception e) {
            String errorMsg = String.format("解析响应体失败: %s", e.getMessage());
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }

    /**
     * 收集匹配结果到Map中
     *
     * @param expr 要处理的表达式
     * @param pattern 正则表达式模式
     * @param resolver 替换值解析器
     * @param resultMap 结果Map
     */
    private static void collectMatches(String expr, Pattern pattern, Function<String, Object> resolver, Map<String, Object> resultMap) {
        if (StringUtils.isBlank(expr)) {
            return;
        }

        Matcher matcher = pattern.matcher(expr);
        while (matcher.find()) {
            String fullMatch = matcher.group(0);
            String arg = matcher.groupCount() > 0 ? matcher.group(1) : "";
            Object value = resolver.apply(arg);
            String newKey = convertToNewKeyFormat(fullMatch);
            resultMap.put(newKey, value);
        }
    }

    /**
     * 将原始匹配表达式转换为新的key格式
     * 例如：$BODY(content.name) -> BODY_content_name
     *
     * @param originalKey 原始匹配表达式
     * @return 转换后的key
     */
    private static String convertToNewKeyFormat(String originalKey) {
        if (originalKey.startsWith("$")) {
            String type = originalKey.substring(1, originalKey.indexOf("("));
            String content = originalKey.substring(originalKey.indexOf("(") + 1, originalKey.length() - 1);
            // 替换方括号为下划线
            content = content.replace("[", "_").replace("]", "_").replace('-', '_');
            return type + "_" + content.replace(".", "_");
        }
        return originalKey;
    }

    public static void main(String[] args) throws Exception {
        // 测试用例1：JSON格式的请求体
        MockRespRequest mockRequest = MockRespRequest.builder()
                .appName("mockservice")
                .context("configservice")
                .env("local")
                .headers(ImmutableMap.of("token", "12344444444"))
                .parameterMap(ImmutableMap.of(
                        "r_e", new String[]{"mockservice", "f150ba78-6b31-4875-86dd-b804c1c4cb1d.W.1"},
                        "r_i", new String[]{"f150ba78-6b31-4875-86dd-b804c1c4cb1d.W.1"},
                        "p_u", new String[]{"123"}
                ))
                .requestBody("{\"content\":{\"name\":[\"qqqq\", \"qqqq1\", \"qqqq2\"],\"value\":444}}")
                .clearUrl("/htestauto/standard/mock/ares/1")
                .url("http://localhost:8080/htestauto/standard/mock/ares/1")
                .method("POST")
                .build();

        String resp = "{\n" +
                "    \"body1\": $BODY(content.name), \n" +
                "    \"body2\": \"$BODY(content.value)\",\n" +
                "    \"path\": [\"$PATH(1)\", \"$PATH(2)\"],\n" +
                "    \"query\": \"$QUERY(p_u)\",\n" +
                "    \"header\": \"$HEADER(token)\n" +
                "}";

        try {
            Map<String, Object> context = MatchBodyRuleParser.parser(resp, mockRequest, new AppInfo(), MockReqSourceEnum.FEIGN.getType());
            System.out.println("匹配结果：");
            context.forEach((key, value) -> System.out.println(key + " => " + value));
        } catch (Exception e) {
            System.err.println("表达式处理失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}