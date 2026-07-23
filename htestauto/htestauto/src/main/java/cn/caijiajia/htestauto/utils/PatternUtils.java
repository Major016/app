package cn.caijiajia.htestauto.utils;

import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/2
 */
public class PatternUtils {

    private PatternUtils() {}

    private static final Pattern PARAM_PATTERN = Pattern.compile("(?<=(?<!\\\\)\\$\\{)(.*?)(?=(?<!\\\\)\\})");

    private static final Pattern PARAM_PATTERN_2 = Pattern.compile("(?<=(?<!\\\\)\\#\\{)(.*?)(?=(?<!\\\\)\\})");
    private static final Pattern CAL_PATTERN = Pattern.compile("[\\\\+\\\\-\\\\*\\\\/\\\\(\\\\%]");

    private static final Pattern ILL_PATTERN = Pattern.compile("[\\\\{\\\\+\\\\-\\\\*\\\\/\\\\(\\\\%]");

    //select user_name, password from plc_user where real_name='$用户姓名$' and real_name='$用户姓名$'
    private static final Pattern FIELD_PATTERN = Pattern.compile("\\$(.*?)\\$");

    //select user_name, password from plc_user where real_name='${用户姓名}$' and real_name='${用户姓名}$'
    private static final Pattern KEY_PATTERN1 = Pattern.compile("(?<=(?<!\\\\)\\$\\{)(.*?)(?=(?<!\\\\)\\}\\$)");

    public static Set<String> findFieldParams(String logicCode) {
        Matcher matcher = FIELD_PATTERN.matcher(logicCode);
        Set<String> paramSet = Sets.newHashSet();
        while (matcher.find()) {
            paramSet.add(matcher.group().replace("$", ""));
        }
        return paramSet;
    }

    public static List<String> findParamsV2(String logicCode) {
        Matcher matcher = PARAM_PATTERN.matcher(logicCode);
        List<String> paramList = new ArrayList<>();
        while (matcher.find()) {
            paramList.add(matcher.group());
        }
        return paramList.stream().distinct().collect(Collectors.toList());
    }

    public static boolean isCalculateParam(String selectParam) {
        Matcher matcher = CAL_PATTERN.matcher(selectParam);
        return matcher.find();
    }

    public static boolean isIllegalParam(String selectParam) {
        Matcher matcher = ILL_PATTERN.matcher(selectParam);
        return matcher.find();
    }

    public static void main11(String[] args) {
        String text = "该问题将在下周修复[~chenxiao2693]， 请注意[~chuyanyan]查收";
        Pattern pattern = Pattern.compile("\\[(.*?)\\]");
        Matcher matcher = pattern.matcher(text);
        List<String> list = new ArrayList<>();
        while (matcher.find()) {
            String s = matcher.group();
            System.out.println("s=" + s);
            char c1 = s.charAt(0);
            char c2 = s.charAt(1);
            char c3 = s.charAt(s.length()-1);
            if (c1 == '[' && c2 == '~' && c3 == ']') {
                String s1 = s.substring(2, s.length()-1);
                list.add(s1);
            }
        }
        System.out.println(list);
    }
    public static void main(String[] args) {
        String code = "driver.find_element(${local_by}$，${local_value}$)";
        List<String> keyParams = findParamsV2(code);
        System.out.println(keyParams);
    }
}
