package cn.caijiajia.htestauto.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author chenxiao
 * @date 2024/3/8
 */
public class HTestAutoUtils {

    private HTestAutoUtils() {}

    /** 获取map中，value最大或者最小值对应的entry
     * @param map map结构
     * @param type 1-最大；2-最小
     * */
    private static Map.Entry<Object, Object> getMaxMinKey(Map<Object, Object> map, Integer type) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        ArrayList<Map.Entry<Object, Object>> list = new ArrayList<>(map.entrySet());
        list.sort(Comparator.comparingInt(a -> Integer.parseInt(String.valueOf(a.getValue()))));
        if (type.equals(1)) {
            return list.get(list.size() - 1);
        }
        return list.get(0);
    }

    public static Map.Entry<Object, Object> getMaxKey(Map<Object, Object> map) {
        return getMaxMinKey(map, 1);
    }

    public static Map.Entry<Object, Object> getMinKey(Map<Object, Object> map) {
        return getMaxMinKey(map, 2);
    }


    /** 判断字符串是否包含中文 */
    public static boolean containsZh(String str) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(str);
        return m.find();
    }

    /** 获取随机uuid前缀部分 */
    public static String getUUIDPrefix() {
        return UUID.randomUUID().toString().split("-")[0];
    }

    public static String getUUID() {
        return UUID.randomUUID().toString().replace("-","");
    }
}
