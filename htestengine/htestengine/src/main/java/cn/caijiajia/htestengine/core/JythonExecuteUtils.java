package cn.caijiajia.htestengine.core;

import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import org.apache.commons.collections.CollectionUtils;
import org.python.core.Py;
import org.python.core.PyFunction;
import org.python.core.PyObject;
import org.python.util.PythonInterpreter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * @author chenxiao
 * @date 2024/3/21
 */
public class JythonExecuteUtils {

    private JythonExecuteUtils() {}

    private static final Logger log = LoggerFactory.getLogger(JythonExecuteUtils.class);

    /** Jython的方式执行python方法
     * @param scriptContent 完整脚本内容
     * @param functionName  函数名
     * @param paramObjects  参数列表
     * */
    public static PythonReturnValue execute(String scriptContent, String functionName, List<Object> paramObjects) {
        if (CollectionUtils.isEmpty(paramObjects)) {
            paramObjects = new ArrayList<>();
        }
        Properties properties = new Properties();
        properties.put("python.console.encoding", "UTF-8");
        properties.put("python.security.respectJavaAccessibility", "false");
        properties.put("python.import.site", "false");

        PythonInterpreter.initialize(properties, System.getProperties(), new String[0]);
        try {
            PythonInterpreter interpreter = new PythonInterpreter();
            interpreter.exec(scriptContent);
            PyFunction pyFunction = interpreter.get(functionName, PyFunction.class);
            PyObject[] params = new PyObject[paramObjects.size()];
            for (int i=0;i<paramObjects.size();i++) {
                params[i] = Py.java2py(paramObjects.get(i));
            }
            PyObject result = pyFunction.__call__(params);
            String finalResult = Py.tojava(result, String.class);
            return PythonReturnValue.builder().code(0).returnValue(finalResult).build();
        } catch (Exception e) {
            log.error("执行python失败: {}", e.getMessage());
            return PythonReturnValue.builder().code(1).returnValue(e.getMessage()).build();
        }
    }

    public static void main(String[] args) {
        String content = "# -*- coding: UTF-8 -*-\n" +
                "import time\n" +
                "import sys\n" +
                "\n" +
                "\n" +
                "def subString(s, start, end):\n" +
                "\treturn s[start : end], \"shaw123\"\n";
        String functionName = "subString";
        List<Object> param = new ArrayList<>();
        param.add("shaw");
        param.add(0);
        param.add(2);
        PythonReturnValue result = execute(content, functionName, param);
        System.out.println(result.getReturnValue());

    }
}
