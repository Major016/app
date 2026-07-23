package cn.caijiajia.htestauto.utils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;

import java.util.Map;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/24 19:56
 */
public class MyStringUtils {

    private MyStringUtils() {

    }

    /**
     * 替换Map参数内容，默认占位符${}
     *
     * @param content 内容模板
     * @param param   参数
     * @return 替换之后内容
     */
    public static String replaceByMap(String content, Map<String, Object> param) {
        StringSubstitutor sub = new StringSubstitutor(param);
        return sub.replace(content);
    }

    /**
     * 增加 空字符串和null相等的判断
     *
     * @param s1
     * @param s2
     * @return
     */
    public static boolean equals(String s1, String s2) {
        if (StringUtils.isBlank(s1) && StringUtils.isBlank(s2)) {
            return true;
        }
        return StringUtils.equals(s1, s2);
    }
}

