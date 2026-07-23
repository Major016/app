package cn.caijiajia.htestengine.utils;

import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/3
 */
public class PatternUtils {

    private PatternUtils() {}

    private static final Pattern PARAM_PATTERN = Pattern.compile("(?<=(?<!\\\\)\\$\\{)(.*?)(?=(?<!\\\\)\\})");

    private static final Pattern PARAM_PATTERN_2 = Pattern.compile("(?<=(?<!\\\\)\\#\\{)(.*?)(?=(?<!\\\\)\\})");
    private static final Pattern CAL_PATTERN = Pattern.compile("[\\\\+\\\\-\\\\*\\\\/\\\\(\\\\%]");

    private static final Pattern ILL_PATTERN = Pattern.compile("[\\\\{\\\\+\\\\-\\\\*\\\\/\\\\(\\\\%]");

    public static Set<String> findParams(String logicCode) {
        Matcher matcher = PARAM_PATTERN.matcher(logicCode);
        Set<String> paramSet = Sets.newHashSet();
        while (matcher.find()) {
            paramSet.add(matcher.group());
        }
        return paramSet;
    }

    public static List<String> findParamsV2(String logicCode) {
        Matcher matcher = PARAM_PATTERN_2.matcher(logicCode);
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
}
