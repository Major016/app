package cn.caijiajia.htestauto.utils;


import cn.caijiajia.htestauto.common.vo.FuncParseResult;
import cn.caijiajia.htestauto.common.vo.FunctionArrayDataVO;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;

import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.alibaba.fastjson.serializer.SerializerFeature.WriteMapNullValue;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/7/2 16:45
 **/
public class FunctionInfoParserUtils {

//    private static final Pattern FUNCTION_DEFINITION_PATTERN = Pattern.compile("[function,def]\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)");
//    private static final Pattern FUNCTION_DEFINITION_PATTERN = Pattern.compile("(?m)^function\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)\\s*\\{");
//    private static final Pattern FUNCTION_CALL_PATTERN = Pattern.compile("\\b([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)");

    //py函数匹配模式
    private static final Pattern PYTHON_DFF_PATTERN= Pattern.compile("(?m)^def\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)\\s*:");
    private static final Pattern PYTHON_DEF_PATTERN= Pattern.compile("(?m)^def\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)\\s*(?:→\\s*[^:]+)?\\s*");

    //js函数匹配模式
    private static final Pattern JS_FUNCTION_PATTERN  = Pattern.compile("(?m)^function\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)\\s*\\{");

    //py注释匹配模式
    private static final Pattern PY_COMMENT_PATTERN = Pattern.compile("(?s)(''{3}.*?''')|(\"{3}.*?\"\"\")");
    //js注释匹配模式
    private static final Pattern JS_COMMENT_PATTERN = Pattern.compile("(?s)(/\\*\\*.*?\\*/)");
    //py与js导入模块匹配模式
    private static final Pattern IMPORT_MODULE_PATTERN = Pattern.compile("(?m)^(from|import) +.+");

    private static String  IMPORT_MODULE="(?m)^(from|import) +.+";
    private static String  LINE_BREAK="\\R{2,}";

    public static List<FunctionArrayDataVO> parseFunction(String funcScript,String codeType) {

        if("Python".equals(codeType)){
            return parseFunction(funcScript,PYTHON_DEF_PATTERN);
        }else if ("JavaScript".equals(codeType)){
            return parseFunction(funcScript,JS_FUNCTION_PATTERN);
        }else{
            return Collections.emptyList();
        }
    }

    public static FuncParseResult parseFuncResult(String funcScript,String codeType) {

        if("Python".equals(codeType)){
            return parseFuncResult(funcScript,PYTHON_DEF_PATTERN,PY_COMMENT_PATTERN,IMPORT_MODULE_PATTERN);
        }else if ("JavaScript".equals(codeType)){
            return parseFuncResult(funcScript,JS_FUNCTION_PATTERN,JS_COMMENT_PATTERN,IMPORT_MODULE_PATTERN);
        }else{
            return null;
        }
    }

    public static FuncParseResult parseFuncResult(String funcScript,Pattern patternFunc,Pattern patternComment,Pattern patternImport) {
        FuncParseResult funcParseResult = new FuncParseResult();

        List<FunctionArrayDataVO> functionArrayDataVOS = parseFunction(funcScript, patternFunc);
        List<String> funcComments = parseFuncComment(funcScript, patternComment);
        List<String> funcModules = parseFuncImport(funcScript, patternImport);

        funcParseResult.setFuncList(functionArrayDataVOS);
        funcParseResult.setCommentList(funcComments);
        funcParseResult.setModuleList(funcModules);

        // 移除所有以 import 开头的行
        // 合并多个连续空行为单个换行符
        String code = funcScript.replaceAll(IMPORT_MODULE, "").replaceAll(LINE_BREAK, "\n").trim();
        funcParseResult.setCodeDetail(code);

        return funcParseResult;
    }
    public static List<FunctionArrayDataVO> parseFunction(String funcScript,Pattern pattern){

        Matcher matcher = pattern.matcher(funcScript);
//        System.out.println("匹配数："+ matcher.groupCount());
        List<FunctionArrayDataVO> children = new ArrayList<>();

        while (matcher.find()) {
            String functionName = matcher.group(1); // 函数名
            String params = matcher.group(2); // 参数字符串
            FunctionArrayDataVO functionArrayDataVO = new FunctionArrayDataVO();
            List<String> parameters = parseParameters(params);
            functionArrayDataVO.setFuncName(functionName);
            functionArrayDataVO.setParamNum(parameters.size());
            String func = String.format("%s(%s)", functionName, String.join(",", parameters));
            functionArrayDataVO.setFunc(func);
            LinkedHashMap<String,Object> paramMap=new LinkedHashMap<>();
            if(CollectionUtils.isNotEmpty(parameters)){
                parameters.forEach(p->{
                    String[] split = p.split("=");
                    if(split.length>0){
                        String key= String.valueOf(split[0]);
                        if(split.length>1){
                            //存在key=value
                            //v是字符串、整型、布尔型、None
                            String v = split[1];
                            paramMap.put(key,v);
                            if(v.startsWith("\"")&&v.endsWith("\"")||v.startsWith("'")&&v.endsWith("'")){
                                String value = v.substring(1, v.length() - 1);
                                paramMap.put(key,value);
                            }else if(isNumeric(v)) {
                                paramMap.put(key,Integer.valueOf(v));
                            } else if ("none".equalsIgnoreCase(v)) {
                                paramMap.put(key,"[NONE]");
                            } else {
                                paramMap.put(key,v);
                            }

                        }else{
                            //只有key=
                            paramMap.put(key,"");
                        }

                    }


                });
            }
            functionArrayDataVO.setParamMap(paramMap);
            children.add(functionArrayDataVO);

        }
        return children;
    }

    //判断是否为数字
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        return pattern.matcher(str).matches();
    }

    public static List<String> parseFuncComment(String funcScript,Pattern pattern) {

        List<String> funcComments = new ArrayList<>();
        Matcher matcher2 = pattern.matcher(funcScript);
        while (matcher2.find()) {
            String funcComment =  matcher2.group(0); // 函数注释
            funcComments.add(funcComment.trim());
        }
        return funcComments;
    }
    public static List<String> parseFuncImport(String funcScript,Pattern pattern) {

        List<String> funcModules = new ArrayList<>();
        Matcher matcher3 = pattern.matcher(funcScript);
        while (matcher3.find()) {
            String funcModule =  matcher3.group(0); // 函数导入
            funcModules.add(funcModule.trim());
        }
        return funcModules;
    }

    public static void main(String[] args) throws FileNotFoundException {
        String funcScript0 = "function myFunction(param1, param2=\"ddd\", param3=None) { /* code */ }";
        String funcScript1 = funcScript0 + "\n" + "function f(a, b){\n" +
                "    function g(){\n" +
                "       console.log('g is called');\n" +
                "    }\n" +
                "   g();\n" +
                "}";
        String funcScript = "def myFunction(param1, param2=\"ddd\", param3=None): /* code */";
        String funcScript3 = "def func1(a, b):\n" +
                "    print(\"这是外部函数\")\n" +
                "    def func2():\n" +
                "        print(\"这是内部函数\")";
//        parseFunction(funcScript,PYTHON_DEF_PATTERN);

        // 文件路径
//        String filePath = "/Users/admin/Downloads/a_download/func1.py";
        String filePath = "/Users/admin/Downloads/a_download/js文件.txt";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            StringBuilder contentBuilder = new StringBuilder();
            String line;

            // 逐行读取并追加到StringBuilder中
            while ((line = reader.readLine()) != null) {
                contentBuilder.append(line).append(System.lineSeparator());
            }

            // 获取整个文件内容
            String fileContent = contentBuilder.toString();
//            System.out.println(fileContent);
//            parseFunction2(fileContent,PYTHON_DEF_PATTERN);
            parseFunction2(fileContent,JS_FUNCTION_PATTERN);
            List<FunctionArrayDataVO> functionArrayDataVOS = parseFunction(fileContent, "JavaScript");
            String funcList=JSON.toJSONString(functionArrayDataVOS,WriteMapNullValue);
            List<FunctionArrayDataVO> functionArrayDataVOS1 = JSON.parseArray(funcList, FunctionArrayDataVO.class);

            System.out.println(functionArrayDataVOS1);
            System.out.println(funcList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void parseFunction2(String funcScript, Pattern pattern) {
//        System.out.println(funcScript);
        Matcher matcher = pattern.matcher(funcScript);
        System.out.println("匹配数："+ matcher.groupCount());
        while (matcher.find()) {
            String functionName = matcher.group(1); // 函数名
            String params = matcher.group(2); // 参数字符串
            System.out.println("Function Name: " + functionName);
            System.out.println("Parameters: " + parseParameters(params));
        }

    }

    private static List<String> parseParameters(String params) {
        List<String> parameters = new ArrayList<>();
        String[] rawParams = params.split(",");
        for (String rawParam : rawParams) {
            String param = rawParam.trim(); // 去除可能的空格
            if (!param.isEmpty()) {
                parameters.add(param);
            }
        }
        return parameters;
    }

    public void test() throws IOException {
//        String filePath = "/Users/admin/Downloads/a_download/func.py";
        String filePath = "/Users/admin/Downloads/a_download/杂文件/py_script.txt";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            StringBuilder contentBuilder = new StringBuilder();
            String line;

            // 逐行读取并追加到StringBuilder中
            while ((line = reader.readLine()) != null) {
                contentBuilder.append(line).append(System.lineSeparator());
            }
            // 获取整个文件内容
            String fileContent = contentBuilder.toString();
            parseFuncResult(fileContent, "Python");
        }
    }

}
