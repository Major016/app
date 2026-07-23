package cn.caijiajia.htestengine.core;

import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author mayongzhi
 * @date 2024/6/12
 */
public class ExecuteJavaScriptUtils {

    private static final Logger log = LoggerFactory.getLogger(ExecuteJavaScriptUtils.class);

    /** 执行python脚本，成功返回执行结果；失败则返回Traceback信息 */
    public static PythonReturnValue execute(String funcName, List<Object> params, String codeDetail) {
        List<String> paramList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(params)) {
            paramList.addAll(params.stream().map(String::valueOf).collect(Collectors.toList()));
        }
        ScriptEngine engine = new ScriptEngineManager().getEngineByName("javascript");
        log.info("执行JavaScript脚本代码:{}",codeDetail);
        StringReader reader = new StringReader(codeDetail);
        try{
            engine.eval(reader);
            Object result = null;
            String output = "";
            if (engine instanceof Invocable) {
                Invocable invoke = (Invocable) engine;
                result =  invoke.invokeFunction(funcName, params.toArray());
                output = result.toString();
                log.info("执行JavaScript脚本返回结果:{}", output);
            }
            List<String> returnValues = new ArrayList<>();
            returnValues.add(output);
            return PythonReturnValue.builder().code(0).returnValues(returnValues).returnValue(returnValues.get(0)).build();
        } catch (Exception e) {
            log.error("执行JavaScript脚本失败: ", e);
//            return PythonReturnValue.builder().code(1).returnValue(Collections.emptyList()).build();
            return PythonReturnValue.builder().code(1).returnValue("执行JavaScript脚本失败: "+e.getMessage()).build();
        }
    }

    public static void main(String[] args) throws Exception {
        long t1 = System.currentTimeMillis();
        String s = "function merge(a, b) {\n" +
                "    c = a * b;\n" +
                "    return cc;\n" +
                "}";
        List<Object> params = new ArrayList<>();
        params.add("3");
        params.add("3");
        PythonReturnValue result = execute("merge", params, s);
        result.getReturnValues().forEach(System.out::println);
        long cost = System.currentTimeMillis() - t1;
        System.out.println(cost);
    }
}
