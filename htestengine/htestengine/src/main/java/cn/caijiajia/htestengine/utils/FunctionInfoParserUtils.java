package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestengine.common.vo.FuncParseResult;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @Author hanmei
 * @Description
 * @Date 2024/7/2 16:45
 **/
public class FunctionInfoParserUtils {

    //py函数匹配模式
    private static final Pattern PYTHON_DEF_PATTERN= Pattern.compile("(?m)^def\\s+([a-zA-Z_$][a-zA-Z_$0-9]*)\\s*\\(([^)]*)\\)\\s*:");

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


    public static FuncParseResult parseFuncResult(String funcScript,String codeType) {

        if("Python".equals(codeType)){
            return parseFuncResult(funcScript,IMPORT_MODULE_PATTERN);
        }else if ("JavaScript".equals(codeType)){
            return parseFuncResult(funcScript,IMPORT_MODULE_PATTERN);
        }else{
            return null;
        }
    }

    public static FuncParseResult parseFuncResult(String funcScript, Pattern patternImport) {
        FuncParseResult funcParseResult = new FuncParseResult();
        List<String> funcModules = parseFuncImport(funcScript, patternImport);
        funcParseResult.setModuleList(funcModules);

        // 移除所有以 import 开头的行
        // 合并多个连续空行为单个换行符
        String code = funcScript.replaceAll(IMPORT_MODULE, "").replaceAll(LINE_BREAK, "\n").trim();
        funcParseResult.setCodeDetail(code);

        return funcParseResult;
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

    @Test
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
            List<String> strings = parseFuncImport(fileContent, IMPORT_MODULE_PATTERN);
            System.out.println(JSON.toJSONString(strings));
        }
    }

}
