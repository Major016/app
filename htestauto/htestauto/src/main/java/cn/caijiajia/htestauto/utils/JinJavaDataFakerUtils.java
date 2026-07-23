package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import com.google.common.collect.ImmutableMap;
import com.hubspot.jinjava.Jinjava;
import com.hubspot.jinjava.JinjavaConfig;
import com.hubspot.jinjava.lib.fn.ELFunctionDefinition;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * JinJava模板渲染工具类，支持DataFaker数据生成
 * 用于动态生成测试数据，支持模板语法
 * 支持两种格式：
 * 2. {{ $xxx.xxx() }} - 简化格式
 * 常用方法示例：
 * - $name.firstName() - 生成名字
 * - $name.lastName() - 生成姓氏
 * - $number.digits(5) - 生成5位数字
 * - $internet.emailAddress() - 生成邮箱地址
 * - $address.city() - 生成城市名
 * - $phoneNumber.cellPhone() - 生成手机号
 * 日期函数（特殊处理，支持字符串时间单位）：
 * - $date.future(10, 'HOURS', 'yyyy-MM-dd') - 生成未来10小时内的日期
 * - $date.future(5, 'DAYS', 'yyyy-MM-dd HH:mm:ss') - 生成未来5天内的日期时间
 * - $date.past(30, 'DAYS', 'yyyy-MM-dd') - 生成过去30天内的日期
 * - $date.between('2024-01-01', '2024-12-31', 'yyyy-MM-dd') - 生成两个日期之间的日期
 * - $date.birthday(18, 65, 'yyyy-MM-dd') - 生成18到65岁之间的生日日期
 * - 支持的时间单位：DAYS/DAY, HOURS/HOUR, MINUTES/MINUTE, SECONDS/SECOND, MILLISECONDS/MILLISECOND
 * 内置函数：
 * - $length(obj) - 获取对象的长度（支持字符串、集合、数组等）
 * - $add(a, b) - 加法运算，返回 a + b
 * - $sub(a, b) - 减法运算，返回 a - b
 * - $mul(a, b) - 乘法运算，返回 a * b
 * - $div(a, b) - 除法运算，返回 a / b（除数不能为0）
 */
@Slf4j
public class JinJavaDataFakerUtils {
    private static final Jinjava jinjava;
    private static final Faker faker;
    private static final Pattern SIMPLIFIED_PATTERN = Pattern.compile("\\{\\{\\s*\\$(\\w+)\\.(\\w+)\\(([^)]*)\\)\\s*}}");
    private static final Pattern EXPRESSION_PATTERN = Pattern.compile("\\{\\{\\s*\\$(\\w+)\\(([^)]+)\\)\\s*}}");
    private static final Pattern REQ_PATH_RULE_PATTERN = Pattern.compile("\\$PATH\\(([^)]*)\\)");
    private static final Pattern REQ_HEADER_RULE_PATTERN = Pattern.compile("\\$HEADER\\(([^)]*)\\)");
    private static final Pattern REQ_QUERY_RULE_PATTERN = Pattern.compile("\\$QUERY\\(([^)]*)\\)");
    private static final Pattern REQ_BODY_RULE_PATTERN = Pattern.compile("\\$BODY\\(([^)]*)\\)");

    static {
        // 配置JinJava
        JinjavaConfig config = JinjavaConfig.newBuilder()
                .withFailOnUnknownTokens(false) // 遇到未知token时失败
                .withTrimBlocks(true) // 启用块修剪
                .withLstripBlocks(true) // 启用块左修剪
                .withMaxRenderDepth(1000) // 设置最大渲染深度
                .build();

        jinjava = new Jinjava(config);
        faker = new Faker(Locale.CHINA);

        // 注册faker到全局上下文
        jinjava.getGlobalContext().put("faker", faker);

        // 注册$BODY函数
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$BODY",
                ReqBodyUtils.class, "getBody", Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$HEADER",
                ReqBodyUtils.class, "getBody", Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$QUERY",
                ReqBodyUtils.class, "getBody", Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$PATH",
                ReqBodyUtils.class, "getBody", Object.class));

        // 注册$length函数，用于获取字符串、集合、数组等的长度
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$length",
                ReqBodyUtils.class, "length", Object.class));
        
        // 注册数学运算函数
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$add",
                ReqBodyUtils.class, "add", Object.class, Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$sub",
                ReqBodyUtils.class, "sub", Object.class, Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$mul",
                ReqBodyUtils.class, "mul", Object.class, Object.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "$div",
                ReqBodyUtils.class, "div", Object.class, Object.class));
        
        // 注册日期函数 - 使用静态方法注册
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_future_3",
                DateHelper.class, "future", int.class, String.class, String.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_future_2",
                DateHelper.class, "future", int.class, String.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_past_3",
                DateHelper.class, "past", int.class, String.class, String.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_past_2",
                DateHelper.class, "past", int.class, String.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_between",
                DateHelper.class, "between", String.class, String.class, String.class));
        jinjava.getGlobalContext().registerFunction(new ELFunctionDefinition("", "date_birthday",
                DateHelper.class, "birthday", int.class, int.class, String.class));
    }

    private JinJavaDataFakerUtils() {
        // 私有构造函数，防止实例化
    }

    /**
     * 日期辅助类，用于处理DataFaker的日期函数
     * 提供对TimeUnit字符串参数的支持
     */
    static class DateHelper {
        private static final Faker faker = new Faker(Locale.CHINA);
        
        /**
         * 将字符串时间单位转换为TimeUnit枚举
         * @param unit 时间单位字符串（DAYS, HOURS, MINUTES, SECONDS等）
         * @return TimeUnit枚举值
         */
        private static TimeUnit parseTimeUnit(String unit) {
            if (unit == null) {
                return TimeUnit.DAYS; // 默认使用天
            }
            String upperUnit = unit.toUpperCase().trim();
            switch (upperUnit) {
                case "DAYS":
                case "DAY":
                    return TimeUnit.DAYS;
                case "HOURS":
                case "HOUR":
                    return TimeUnit.HOURS;
                case "MINUTES":
                case "MINUTE":
                    return TimeUnit.MINUTES;
                case "SECONDS":
                case "SECOND":
                    return TimeUnit.SECONDS;
                case "MILLISECONDS":
                case "MILLISECOND":
                    return TimeUnit.MILLISECONDS;
                default:
                    throw new IllegalArgumentException("不支持的时间单位: " + unit + "，支持的单位: DAYS, HOURS, MINUTES, SECONDS, MILLISECONDS");
            }
        }
        
        /**
         * 生成未来的日期
         * @param atMost 最多多少时间单位
         * @param unit 时间单位（字符串形式：DAYS, HOURS, MINUTES等）
         * @param pattern 日期格式
         * @return 格式化后的未来日期字符串
         */
        public static String future(int atMost, String unit, String pattern) {
            TimeUnit timeUnit = parseTimeUnit(unit);
            return faker.date().future(atMost, timeUnit, pattern);
        }
        
        /**
         * 生成未来的日期（使用默认格式）
         * @param atMost 最多多少时间单位
         * @param unit 时间单位（字符串形式：DAYS, HOURS, MINUTES等）
         * @return 格式化后的未来日期字符串
         */
        public static String future(int atMost, String unit) {
            TimeUnit timeUnit = parseTimeUnit(unit);
            return faker.date().future(atMost, timeUnit).toString();
        }
        
        /**
         * 生成过去的日期
         * @param atMost 最多多少时间单位
         * @param unit 时间单位（字符串形式：DAYS, HOURS, MINUTES等）
         * @param pattern 日期格式
         * @return 格式化后的过去日期字符串
         */
        public static String past(int atMost, String unit, String pattern) {
            TimeUnit timeUnit = parseTimeUnit(unit);
            return faker.date().past(atMost, timeUnit, pattern);
        }
        
        /**
         * 生成过去的日期（使用默认格式）
         * @param atMost 最多多少时间单位
         * @param unit 时间单位（字符串形式：DAYS, HOURS, MINUTES等）
         * @return 格式化后的过去日期字符串
         */
        public static String past(int atMost, String unit) {
            TimeUnit timeUnit = parseTimeUnit(unit);
            return faker.date().past(atMost, timeUnit).toString();
        }
        
        /**
         * 生成两个日期之间的日期
         * @param from 开始日期（格式：yyyy-MM-dd）
         * @param to 结束日期（格式：yyyy-MM-dd）
         * @param pattern 输出日期格式
         * @return 格式化后的日期字符串
         */
        public static String between(String from, String to, String pattern) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat outputFormat = new SimpleDateFormat(pattern);
                Date fromDate = inputFormat.parse(from);
                Date toDate = inputFormat.parse(to);
                Date resultDate = faker.date().between(fromDate, toDate);
                return outputFormat.format(resultDate);
            } catch (ParseException e) {
                throw new IllegalArgumentException("日期格式错误，请使用 yyyy-MM-dd 格式，from: " + from + ", to: " + to, e);
            }
        }
        
        /**
         * 生成生日日期
         * @param minAge 最小年龄
         * @param maxAge 最大年龄
         * @param pattern 日期格式
         * @return 格式化后的生日日期字符串
         */
        public static String birthday(int minAge, int maxAge, String pattern) {
            SimpleDateFormat outputFormat = new SimpleDateFormat(pattern);
            Date birthdayDate = faker.date().birthday(minAge, maxAge);
            return outputFormat.format(birthdayDate);
        }
    }

    static class ReqBodyUtils {
        public static Object getBody(Object input) {
            return input;
        }
        
        /**
         * 获取对象的长度
         * 支持字符串、Collection、数组等
         * @param obj 要获取长度的对象
         * @return 长度值，如果对象为null返回0
         */
        public static int length(Object obj) {
            if (obj == null) {
                return 0;
            }
            if (obj instanceof CharSequence) {
                return ((CharSequence) obj).length();
            }
            if (obj instanceof Collection) {
                return ((Collection<?>) obj).size();
            }
            if (obj instanceof Map) {
                return ((Map<?, ?>) obj).size();
            }
            if (obj.getClass().isArray()) {
                return java.lang.reflect.Array.getLength(obj);
            }
            // 对于其他类型，尝试转换为字符串后获取长度
            return obj.toString().length();
        }
        
        /**
         * 加法运算
         * @param a 第一个操作数
         * @param b 第二个操作数
         * @return 两数之和
         */
        public static double add(Object a, Object b) {
            return toDouble(a) + toDouble(b);
        }
        
        /**
         * 减法运算
         * @param a 第一个操作数
         * @param b 第二个操作数
         * @return 两数之差
         */
        public static double sub(Object a, Object b) {
            return toDouble(a) - toDouble(b);
        }
        
        /**
         * 乘法运算
         * @param a 第一个操作数
         * @param b 第二个操作数
         * @return 两数之积
         */
        public static double mul(Object a, Object b) {
            return toDouble(a) * toDouble(b);
        }
        
        /**
         * 除法运算
         * @param a 第一个操作数（被除数）
         * @param b 第二个操作数（除数）
         * @return 两数之商
         * @throws ArithmeticException 如果除数为0
         */
        public static double div(Object a, Object b) {
            double divisor = toDouble(b);
            if (divisor == 0) {
                throw new ArithmeticException("除数不能为0");
            }
            return toDouble(a) / divisor;
        }
        
        /**
         * 将对象转换为double类型
         * @param obj 要转换的对象
         * @return double值
         * @throws NumberFormatException 如果对象无法转换为数字
         */
        private static double toDouble(Object obj) {
            if (obj == null) {
                return 0.0;
            }
            if (obj instanceof Number) {
                return ((Number) obj).doubleValue();
            }
            try {
                return Double.parseDouble(obj.toString());
            } catch (NumberFormatException e) {
                throw new NumberFormatException("无法将 '" + obj + "' 转换为数字");
            }
        }
    }

    /**
     * 渲染JinJava模板字符串
     * @param template JinJava模板字符串
     * @return 渲染后的输出结果
     * @throws RuntimeException 如果模板渲染出错
     */
    public static String render(String template) {
        return render(template, new HashMap<>());
    }

    /**
     * 渲染JinJava模板字符串，支持自定义上下文数据
     * @param template JinJava模板字符串
     * @param context 自定义上下文数据
     * @return 渲染后的输出结果
     * @throws RuntimeException 如果模板渲染出错
     */
    public static String render(String template, Map<String, Object> context) {
        // 处理简化格式的模板
        String processedTemplate = processSimplifiedTemplate(template);
        // 处理请求相关规则
        processedTemplate = processRequestRules(processedTemplate);
        log.info("template: {}", template);
        log.info("processedTemplate: {}", processedTemplate);
        log.info("context: {}", context);
        // 渲染模板
        return jinjava.render(processedTemplate, context);
    }

    /**
     * 计算参数个数（简单实现，通过逗号分隔计数）
     * @param params 参数字符串
     * @return 参数个数
     */
    private static int countParams(String params) {
        if (params == null || params.trim().isEmpty()) {
            return 0;
        }
        // 简单的逗号计数（不考虑嵌套情况）
        int count = 1;
        for (char c : params.toCharArray()) {
            if (c == ',') {
                count++;
            }
        }
        return count;
    }

    /**
     * 处理简化格式的模板（将 $xxx.xxx() 转换为 faker.xxx.xxx()）
     * @param template 原始模板
     * @return 处理后的模板
     */
    private static String processSimplifiedTemplate(String template) {
        // 处理通用格式 $xxx('xxx', 'xx')
        Matcher expressionMatcher = EXPRESSION_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (expressionMatcher.find()) {
            String method = expressionMatcher.group(1);
            String params = expressionMatcher.group(2);

            // 排除特殊请求函数和内置函数
            if (method.equals("BODY") || method.equals("QUERY") ||
               method.equals("HEADER") || method.equals("PATH") || method.equals("length") ||
               method.equals("add") || method.equals("sub") || method.equals("mul") || method.equals("div")) {
                // 保持原样
                expressionMatcher.appendReplacement(result, Matcher.quoteReplacement(expressionMatcher.group(0)));
                continue;
            }

            // 处理参数，保持原始格式
            String replacement = String.format("{{ faker.%s(%s) }}", method, params);
            expressionMatcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        expressionMatcher.appendTail(result);

        // 处理原有的简化格式
        Matcher matcher = SIMPLIFIED_PATTERN.matcher(result.toString());
        result = new StringBuffer();

        while (matcher.find()) {
            String category = matcher.group(1);
            String method = matcher.group(2);
            String params = matcher.group(3);

            // 排除特殊请求函数和内置函数
            if (category.equals("BODY") || category.equals("QUERY") ||
                category.equals("HEADER") || category.equals("PATH") || category.equals("length") ||
                category.equals("add") || category.equals("sub") || category.equals("mul") || category.equals("div")) {
                // 保持原样
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }

            // 特殊处理date类别，使用注册的date函数
            String replacement;
            if (category.equals("date")) {
                // 计算参数个数
                int paramCount = countParams(params);
                String functionName = "date_" + method;
                if (method.equals("future") || method.equals("past")) {
                    functionName += "_" + paramCount;
                }
                replacement = String.format("{{ %s(%s) }}", functionName, params);
            } else {
                replacement = String.format("{{ faker.%s().%s(%s) }}", category, method, params);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }


    /**
     * 处理请求相关规则（PATH、HEADER、QUERY、BODY）
     */
    private static String processRequestRules(String template) {
        String result = template;

        // 处理PATH规则
        result = processRequestRule(result, REQ_PATH_RULE_PATTERN, "PATH");

        // 处理HEADER规则
        result = processRequestRule(result, REQ_HEADER_RULE_PATTERN, "HEADER");

        // 处理QUERY规则
        result = processRequestRule(result, REQ_QUERY_RULE_PATTERN, "QUERY");

        // 处理BODY规则
        result = processRequestRule(result, REQ_BODY_RULE_PATTERN, "BODY");

        return result;
    }

    /**
     * 处理单个请求规则
     */
    private static String processRequestRule(String template, Pattern pattern, String ruleType) {
        Matcher matcher = pattern.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String param = matcher.group(1);
            String normalizedParam = param.replace("[", "_").replace("]", "_").replace('-', '_');
            // 再处理点号
            normalizedParam = normalizedParam.replace('.', '_');
            String replacement = String.format("%s_%s", ruleType, normalizedParam);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 示例用法
     */
    public static void main(String[] args) {
        try {
//             测试用例1：JSON格式的请求体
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

            // 示例：使用简化格式的模板
            String template = "{\n" +
                    "    \"data\": [\n" +
                    "        {% for i in range(0, $length($PATH(1))) %}\n" +
                    "        {% if i>0 %},{% endif %}\n" +
                    "        {\n" +
                    "            \"id\": {{i}},\n" +
                    "            \"firstname\": \"{{$name.firstName()}}\",\n" +
                    "            \"lastname\": \"{{$name.lastName()}}\",\n" +
                    "            \"reqPath\": \"{{$PATH(1)}}\",\n" +
                    "            \"reqHeader\": \"{{$HEADER(x-token)}}\",\n" +
                    "            \"reqQuery\": \"{{$QUERY(name)}}\",\n" +
                    "            \"reqBody\": \"{{$BODY(content)}}\",\n" +
                    "            \"firstnameLength\": {{$length($name.firstName())}}\n" +
                    "        }\n" +
                    "        {% endfor %}\n" +
                    "    ],\n" +
                    "    \"reqPath\": \"{{$PATH(1)}}\",\n" +
                    "    \"reqHeader\": \"{{$HEADER(x-token)}}\",\n" +
                    "    \"reqQuery\": \"{{$QUERY(name)}}\",\n" +
                    "    \"reqBody\": \"{{$BODY(content)}}\",\n" +
                    "    \"pathLength\": {{$sub($length($PATH(1)), 1)}}\n" +
                    "\n" +
                    "}";

            // 创建上下文并设置请求体
            Map<String, Object> context = new HashMap<>();
            context.put("PATH_2", "standard");
            context.put("HEADER_token", "12344444444");
            context.put("QUERY_p_u", "123");
            context.put("PATH_1", "htestauto");
            context.put("BODY_content", 4);
            context.put("BODY_content_name_0_", "张三1");

            String output = render(template, context);
            System.out.println("生成的测试数据：");
            System.out.println(output);
//            final Faker faker;
//            faker = new Faker(Locale.CHINA);
//            System.out.println(faker.expression("#{letterify 'test????test'}"));

            // 测试数学运算函数
            System.out.println("\n========== 测试数学运算函数 ==========");
            
            String mathTemplate1 = "{{ $add(10, 5) }}";
            System.out.println("加法测试: " + mathTemplate1 + " = " + render(mathTemplate1, new HashMap<>()));
            
            String mathTemplate2 = "{{ $sub(10, 5) }}";
            System.out.println("减法测试: " + mathTemplate2 + " = " + render(mathTemplate2, new HashMap<>()));
            
            String mathTemplate3 = "{{ $mul(10, 5) }}";
            System.out.println("乘法测试: " + mathTemplate3 + " = " + render(mathTemplate3, new HashMap<>()));
            
            String mathTemplate4 = "{{ $div(10, 5) }}";
            System.out.println("除法测试: " + mathTemplate4 + " = " + render(mathTemplate4, new HashMap<>()));
            
            // 测试组合使用
            String mathTemplate5 = "{{ $add($mul(3, 4), $sub(10, 2)) }}";
            System.out.println("组合运算测试: " + mathTemplate5 + " = " + render(mathTemplate5, new HashMap<>()));
            
            // 测试与变量结合使用
            Map<String, Object> mathContext = new HashMap<>();
            mathContext.put("x", 20);
            mathContext.put("y", 4);
            String mathTemplate6 = "{{ $div(x, y) }}";
            System.out.println("变量运算测试: " + mathTemplate6 + " = " + render(mathTemplate6, mathContext));
            
            // 测试日期函数
            System.out.println("\n========== 测试日期函数 ==========");
            
            String dateTemplate1 = "{{ $date.future(10, 'HOURS', 'yyyy-MM-dd HH:mm:ss') }}";
            System.out.println("未来时间测试(HOURS): " + dateTemplate1 + " = " + render(dateTemplate1, new HashMap<>()));
            
            String dateTemplate2 = "{{ $date.future(5, 'DAYS', 'yyyy-MM-dd') }}";
            System.out.println("未来时间测试(DAYS): " + dateTemplate2 + " = " + render(dateTemplate2, new HashMap<>()));
            
            String dateTemplate3 = "{{ $date.past(30, 'DAYS', 'yyyy-MM-dd') }}";
            System.out.println("过去时间测试(DAYS): " + dateTemplate3 + " = " + render(dateTemplate3, new HashMap<>()));
            
            String dateTemplate4 = "{{ $date.past(60, 'MINUTES', 'yyyy-MM-dd HH:mm:ss') }}";
            System.out.println("过去时间测试(MINUTES): " + dateTemplate4 + " = " + render(dateTemplate4, new HashMap<>()));
            
            String dateTemplate5 = "{{ $date.between('2024-01-01', '2024-12-31', 'yyyy-MM-dd') }}";
            System.out.println("日期区间测试: " + dateTemplate5 + " = " + render(dateTemplate5, new HashMap<>()));
            
            String dateTemplate6 = "{{ $date.birthday(18, 65, 'yyyy-MM-dd') }}";
            System.out.println("生日测试: " + dateTemplate6 + " = " + render(dateTemplate6, new HashMap<>()));
            
            // 测试多次调用，验证不再出现随机失败
            System.out.println("\n========== 连续调用10次测试稳定性 ==========");
            for (int i = 0; i < 10; i++) {
                String result = render("{{ $date.future(10, 'HOURS', 'yyyy-MM-dd') }}", new HashMap<>());
                System.out.println("第" + (i + 1) + "次: " + result);
            }
            
        } catch (RuntimeException e) {
            System.err.println("渲染错误：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
