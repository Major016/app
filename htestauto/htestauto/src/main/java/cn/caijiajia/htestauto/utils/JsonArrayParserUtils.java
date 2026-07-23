package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.exception.HTestAutoException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/6/30 10:07
 */

@Slf4j
public class JsonArrayParserUtils {
    private static void parseJson(String prefix, JSONObject jsonObject, Map<String, Integer> resultMap) {
        if (jsonObject == null) {
            return; // 检查null
        }
        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            String newPrefix = buildPrefix(prefix, key);

            if (value instanceof JSONObject) {
                parseJson(newPrefix, (JSONObject) value, resultMap);
            } else if (value instanceof JSONArray) {
                resultMap.put(newPrefix, ((JSONArray) value).size());
                parseJsonArray(newPrefix, (JSONArray) value, resultMap);
            }
        }
    }

    private static void parseJsonArray(String prefix, JSONArray jsonArray, Map<String, Integer> resultMap) {
        if (jsonArray == null) {
            return; // 检查null
        }

        for (int i = 0; i < jsonArray.size(); i++) {
            Object value = jsonArray.get(i);
            String newPrefix = buildPrefix(prefix, i + 1);

            if (value instanceof JSONObject) {
                parseJson(newPrefix, (JSONObject) value, resultMap);
            } else if (value instanceof JSONArray) {
                parseJsonArray(newPrefix, (JSONArray) value, resultMap);
            }
        }
    }

    private static String buildPrefix(String prefix, String key) {
        return prefix.isEmpty() ? "/" + key : prefix + "/" + key;
    }

    private static String buildPrefix(String prefix, int index) {
        return prefix.isEmpty() ? "/" + index : prefix + "/" + index;
    }

    public static Map<String, Integer> parseJsonArraySizeToMap(String jsonValue) {
        if (StringUtils.isEmpty(jsonValue)) {
            throw new HTestAutoException("jsonString不能为空！");
        }

        Map<String, Integer> resultMap = new LinkedHashMap<>();
        try {
            Object parsedJson = JSON.parse(jsonValue);
            if (parsedJson instanceof JSONObject) {
                JSONObject jsonObject = (JSONObject) parsedJson;
                parseJson("", jsonObject, resultMap);
            } else if (parsedJson instanceof JSONArray) {
                JSONArray jsonArray = (JSONArray) parsedJson;
                parseJsonArray("/ROOT", jsonArray, resultMap);
            } else {
                log.warn("解析Json数据为基本类型：" + jsonValue);
                throw new HTestAutoException("解析Json数据为基本类型:" + jsonValue);
            }
        } catch (JSONException e) {
            // 处理解析失败的情况
            log.warn("解析Json数据出错: ", e);
            throw new HTestAutoException("解析Json数据出错:" + e.getMessage());
        }
        return resultMap;
    }


//    public static void main(String[] args) {
//        String jsonValue = "";
//        Map<String, Integer> resultMap = parseJsonArrayToMap(jsonValue);
//        System.out.println(resultMap);
//    }
}


