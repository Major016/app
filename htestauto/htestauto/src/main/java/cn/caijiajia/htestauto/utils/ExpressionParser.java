package cn.caijiajia.htestauto.utils;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 表达式解析器
 * 用于预处理和转换Mock规则表达式
 */
@Slf4j
public class ExpressionParser {

    private static final Pattern REQ_PATH_PATTERN = Pattern.compile("get\\(req_path(?:,([^)]+))?\\)");
    private static final Pattern REQ_HEADER_PATTERN = Pattern.compile("get\\(req_header,([^)]+)\\)");
    private static final Pattern REQ_QUERY_PATTERN = Pattern.compile("get\\(req_query,([^)]+)\\)");
    private static final Pattern REQ_BODY_PATTERN = Pattern.compile("get_value_by_json_path\\(req_body,([^)]+)\\)");
    private static final Pattern NOT_PATTERN = Pattern.compile("not\\(([^)]+)\\)");

    public static String preprocess(String expression, MockRequest request, String processedPath) {
        if (StringUtils.isBlank(expression)) {
            return expression;
        }

        try {

            // 1. 处理not操作符
            expression = replaceFunction(expression, NOT_PATTERN, arg -> {
                String value = "";
                switch (arg) {
                    case "req_path":
                        value = request.getClearUrl() != null ? request.getClearUrl() : "";
                        break;
                    case "req_query":
                        value = request.getParameterMap() != null ? JSONObject.toJSONString(request.getParameterMap()) : "";
                        break;
                    case "req_body":
                        value = request.getRequestBody() != null ? request.getRequestBody() : "";
                        break;
                    case "req_header":
                        value = request.getHeaders() != null ? JSONObject.toJSONString(request.getHeaders()) : "";
                        break;
                    default:
                        value = "";
                }
                return quote(value);
            });

            // 2. 处理请求路径
            expression = replaceFunction(expression, REQ_PATH_PATTERN, key -> {
                if (processedPath == null) {
                    return quote("");
                }

                if (StringUtils.isBlank(key)) {
                    return quote(processedPath);
                }

                try {
                    int index = Integer.parseInt(key.trim());
                    String[] pathSegments = processedPath.split("/");
                    if (index >= 0 && index < pathSegments.length) {
                        return quote(pathSegments[index]);
                    }
                    log.error("[htestmock] 路径索引超出范围: index={}, path={}", index, processedPath);
                    return quote("");
                } catch (NumberFormatException e) {
                    log.error("[htestmock] 无效的路径索引: key={}, error={}", key, e.getMessage());
                    return quote("");
                }
            });

            // 3. 处理请求头
            expression = replaceFunction(expression, REQ_HEADER_PATTERN, key -> {
                String value = "";
                if (request.getHeaders() != null && request.getHeaders().containsKey(key)) {
                    value = String.join(",", request.getHeaders().get(key));
                }
                return quote(value);
            });

            // 4. 处理请求参数
            expression = replaceFunction(expression, REQ_QUERY_PATTERN, key -> {
                String value = "";
                if (request.getParameterMap() != null && request.getParameterMap().containsKey(key)) {
                    value = String.join(",", request.getParameterMap().get(key));
                }
                return quote(value);
            });

            // 5. 处理请求体
            expression = replaceFunction(expression, REQ_BODY_PATTERN, path -> {
                try {
                    if (StringUtils.isBlank(request.getRequestBody())) {
                        return quote("");
                    }
                    
                    // 验证是否为有效的JSON格式11
                    try {
                        JSONObject.parseObject(request.getRequestBody());
                    } catch (Exception e) {
                        log.error("[htestmock] 请求体不是有效的JSON格式: body={}", request.getRequestBody());
                        return quote(request.getRequestBody());
                    }
                    
                    Object val = JsonPath.read(request.getRequestBody(), path);
                    if (val == null) {
                        return quote("");
                    }
                    // 处理数值类型
                    if (val instanceof Number) {
                        return val.toString();
                    }
                    return quote(val.toString());
                } catch (Exception e) {
                    log.info("[htestmock] JSON路径解析失败: path={}, error={}", path, e.getMessage());
                    return quote("");
                }
            });

            return expression;
        } catch (Exception e) {
            String errorMsg = String.format("[htestmock] 表达式预处理失败: expression=%s, error=%s", expression, e.getMessage());
            log.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }
    /**
     * 将字符串加上双引号（转义）
     */
    private static String quote(String s) {
        if (s == null) {
            return "\"\"";
        }
        // 如果是数字，不添加引号
        if (s.matches("-?\\d+(\\.\\d+)?")) {
            return s;
        }
        return "\"" + s.replace("\"", "\\\"") + "\"";
    }

    /**
     * 通用替换方法（带 lambda 处理）
     */
    private static String replaceFunction(String expr, Pattern pattern, Function<String, String> resolver) {
        Matcher matcher = pattern.matcher(expr);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String arg = matcher.groupCount() > 0 ? matcher.group(1) : "";
            String replacement = resolver.apply(arg);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        MockRequest mockRequest = MockRequest.builder()
                .appName("mockservice")
                .context("configservice")
                .env("local")
                .headers(ImmutableMap.of(
                        "Content-Type", ImmutableList.of("application/json; charset=utf-8"),
                        "token", ImmutableList.of("123")
                ))
                .parameterMap(ImmutableMap.of(
                        "r_e", new String[]{"mockservice"},
                        "r_i", new String[]{"f150ba78-6b31-4875-86dd-b804c1c4cb1d.W.1"},
                        "p_u", new String[]{"123"}
                ))
                .requestBody("ares")
                .clearUrl("/htestauto/standard/mock/ares/1")
                .url("http://localhost:8080/htestauto/standard/mock/ares/1")
                .method("POST")
                .build();

        //  String rule = "((not(req_header) contains \"123\" and not(req_header) !contains \"333\" and get(req_header,token) in \"123,234\" and get(req_header,token) not_in \"456,789\" and get(req_header,token) startsWith \"1\" and get(req_header,token) endsWith \"2\" and get(req_header,token) >= 444) and (not(req_path) contains \"123\" and not(req_path) !contains \"333\" and get(req_path,token) in \"123,234\" and get(req_path,token) not_in \"456,789\" and get(req_path,token) startsWith \"1\" and get(req_path,token) endsWith \"2\" and get(req_path,token) >= 444) and (not(req_query) contains \"123\" and not(req_query) !contains \"333\" and get(req_query,token) in \"123,234\" and get(req_query,token) not_in \"456,789\" and get(req_query,token) startsWith \"1\" and get(req_query,token) endsWith \"2\" and get(req_query,token) >= 444) and (not(req_body) contains \"123\" and not(req_body) !contains \"333\" and get_value_by_json_path(req_body,$.content.value) in \"123,234\" and get_value_by_json_path(req_body,$.content.value) not_in \"456,789\" and get_value_by_json_path(req_body,$.content.value) startsWith \"1\" and get_value_by_json_path(req_body,$.content.value) !endsWith \"2\" and get_value_by_json_path(req_body,$.content.value) <= 444))";
//        String rule = "((not(req_header) contains \"123\" and not(req_header) not_contains \"333\" and get(req_header,token) ins \"123,234\" and get(req_header,token) not_ins \"456,789\" and get(req_header,token) startsWith \"1\" and get(req_header,token) endsWith \"2\" and get(req_header,token) >= 444) and (not(req_path) contains \"123\" and not(req_path) not_contains \"333\" and get(req_path,token) ins \"123,234\" and get(req_path,token) not_ins \"456,789\" and get(req_path,token) startsWith \"1\" and get(req_path,token) endsWith \"2\" and get(req_path,token) >= 444) and (not(req_query) contains \"123\" and not(req_query) not_contains \"333\" and get(req_query,token) ins \"123,234\" and get(req_query,token) not_ins \"456,789\" and get(req_query,token) startsWith \"1\" and get(req_query,token) endsWith \"2\" and get(req_query,token) >= 444) and (not(req_body) contains \"123\" and not(req_body) not_contains \"333\" and get_value_by_json_path(req_body,$.content.name) ins \"123,234\" and get_value_by_json_path(req_body,$.content.name) not_ins \"456,789\" and get_value_by_json_path(req_body,$.content.name) startsWith \"1\" and get_value_by_json_path(req_body,$.content.name) not_endsWith \"2\" and get_value_by_json_path(req_body,$.content.name) <= 444))";
        String rule = "(get(req_path, 1) == 1)";
        try {
            String script = ExpressionParser.preprocess(rule, mockRequest, "");
            System.out.println("预处理后的表达式: " + script);
            boolean result = QLExpressEvaluator.evaluate(script);
            System.out.println("规则评估结果: " + result);
        } catch (Exception e) {
            System.err.println("表达式处理失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}