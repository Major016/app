package cn.caijiajia.htestengine.utils;

import org.apache.commons.text.StringSubstitutor;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
public class EngineStringUtils {

    private EngineStringUtils() {}

    /**
     * 替换Map参数内容，默认占位符${}
     * @param content 内容模板
     * @param param   参数
     * @return 替换之后内容
     */
    public static String replaceByMap(String content, Map<String, Object> param) {
        StringSubstitutor sub = new StringSubstitutor(param);
        return sub.replace(content);
    }

    /**
     * 替换Map参数内容，默认占位符#{名称}
     * @param content 内容模板
     * @param param   参数
     * @return 替换之后内容
     */
    public static String replaceVariable(String content, Map<String, Object> param) {
        String finalResult = content;
        for (Map.Entry<String, Object> entry : param.entrySet()) {
            String old = String.format("#{%s}", entry.getKey());
            finalResult = finalResult.replace(old, String.valueOf(entry.getValue()));
        }
        return finalResult;
    }

    /** 替换接口路径
     * @param path 接口路径，例如：/test/{id}/{name}
     * @param paramMap 参数名和参数值，例如：{"id": "1", "name": "测试"}
     * */
    public static String replaceApiPath(String path, Map<String, String> paramMap) {
        if (paramMap == null || paramMap.isEmpty()) {
            return path;
        }
        String finalPath = path;
        for (Map.Entry<String, String> entry : paramMap.entrySet()) {
            String s1 = String.format("{%s}", entry.getKey());
            finalPath = finalPath.replace(s1, entry.getValue());
        }
        return finalPath;
    }

    public static boolean objectEquals(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return String.valueOf(obj1).equals(String.valueOf(obj2));
    }

    public static boolean objectContains(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return String.valueOf(obj1).contains(String.valueOf(obj2));
    }

    public static boolean objectIn(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        //将obj2转化为字符串，通过逗号分割并去除前后空格
        String[] strArr = String.valueOf(obj2).split(",");
        for (String str : strArr) {
            //判断obj1是否在数组中
            if (String.valueOf(obj1).equalsIgnoreCase(str.trim())) {
                return true;
            }
        }

        return false;
    }

    public static boolean objectStartsWith(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return String.valueOf(obj1).startsWith(String.valueOf(obj2));
    }
    public static boolean objectEndsWith(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return String.valueOf(obj1).endsWith(String.valueOf(obj2));
    }

    /**
     *
     * @param obj1 actualValue
     * @param obj2 expectValue
     * @return
     */
    public static boolean objectRegexPatternMatcher(Object obj1, Object obj2) {

        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
//        return Pattern.matches(String.valueOf(expectValue), String.valueOf(actualValue));
        return Pattern.matches(String.valueOf(obj2), String.valueOf(obj1));

    }

    public static String getUUIDPrefix() {
        return UUID.randomUUID().toString().split("-")[0];
    }

}
