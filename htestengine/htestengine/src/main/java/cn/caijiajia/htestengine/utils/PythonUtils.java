package cn.caijiajia.htestengine.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
public class PythonUtils {

    private static final String SYS_ARGV_NAME_FORMAT = "python_sys_argv_%s";

    private static final String SYS_ARGV_FORMAT = "sys.argv[%s]";

    private static final String PYTHON_RETURN_PARAM_NAME = "function_final_result";

    /** 添加系统参数到python函数末尾
     * python_sys_argv_1 = sys.argv[1]
     * python_sys_argv_2 = sys.argv[2]
     * function_final_result = subString(python_sys_argv_1, python_sys_argv_2)
     * print(function_final_result)
     *
     * @param functionName 函数名
     * @param codeDetail python代码
     * @param paramNum   函数的参数个数
     * */
    public static String appendSysArg(String functionName, String codeDetail, Integer paramNum) {
        StringBuilder finalContent = new StringBuilder(codeDetail);
        List<String> paramNameList = new ArrayList<>();
        for (int i=1;i<=paramNum;i++) {
            String sysArgvName = String.format(SYS_ARGV_NAME_FORMAT, i);
            paramNameList.add(sysArgvName);
            String line = String.format(SYS_ARGV_FORMAT, i);
            String oneLine = sysArgvName + "=" + line;

            finalContent.append("\n");
            finalContent.append(oneLine);
        }
        if (paramNum == 0) {
            //不存在参数
            finalContent.append("\n");
            finalContent.append(String.format("%s=%s()", PYTHON_RETURN_PARAM_NAME, functionName));
            finalContent.append("\n");
            finalContent.append(String.format("print(%s)", PYTHON_RETURN_PARAM_NAME));
        } else {
            //存在参数
            finalContent.append("\n");
            String paramStr = String.join(",", paramNameList);
            finalContent.append(String.format("%s=%s(%s)", PYTHON_RETURN_PARAM_NAME, functionName, paramStr));
            finalContent.append("\n");
            finalContent.append(String.format("print(%s)", PYTHON_RETURN_PARAM_NAME));
        }
        return finalContent.toString();
    }

    public static void main(String[] args) {
        String code = "def substring(string, start, end):\n" +
                "    return string[start:end]";
        String functionName = "substring";
        System.out.println(appendSysArg(functionName, code, 3));
    }
}
