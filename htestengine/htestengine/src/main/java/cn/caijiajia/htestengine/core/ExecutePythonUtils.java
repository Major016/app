package cn.caijiajia.htestengine.core;

import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.FileStreamUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public class ExecutePythonUtils {

    private static final Logger log = LoggerFactory.getLogger(ExecutePythonUtils.class);

    private static final String PYTHON_FILE_PATH = "/opt/python_file";

    /** 执行python脚本
     * @param fileMark   文件名称，格式：{funcName}_{updatedAt}={函数名}_{更新时间戳}
     * @param codeDetail 脚本内容
     * @param params     参数列表
     * @param fileMarkAndModuleCodeMap 模块列表
     * */
    public static PythonReturnValue execute(String fileMark, String codeDetail, List<Object> params, Map<String,String> fileMarkAndModuleCodeMap) {
        try {
            if(fileMarkAndModuleCodeMap !=null && !fileMarkAndModuleCodeMap.isEmpty()){
                createPythonModuleFile(fileMarkAndModuleCodeMap);
            }
            createPythonFile(fileMark, codeDetail);
            String filepath = PYTHON_FILE_PATH + "/" + fileMark + ".py";
            return doExecute(filepath, params);
        } catch (Exception e) {
            log.error("执行python脚本文件失败: ", e);
//            return PythonReturnValue.builder().code(1).returnValue(Collections.emptyList()).build();
            return PythonReturnValue.builder().code(1).returnValue(StringUtils.isNotEmpty(e.getMessage())?e.getMessage():"执行python脚本文件失败").build();
        }
    }

    /** 执行python脚本
     * 格式：python脚本文件格式，{funcName}_{updatedAt}
     * @param fileMarkAndModuleCodeMap 模块列表
     * */
    public static void createPythonModuleFile(Map<String,String> fileMarkAndModuleCodeMap) {
        try {
            if(fileMarkAndModuleCodeMap ==null || fileMarkAndModuleCodeMap.isEmpty()){
                return;
            }
            for (Map.Entry<String, String> entry : fileMarkAndModuleCodeMap.entrySet()) {
                String fileMark = entry.getKey();
                String codeDetail = entry.getValue();
                createPythonFile(fileMark, codeDetail);
            }
        } catch (Exception e) {
            log.error("生成python脚本依赖模块文件失败: ", e);
            throw new HTestEngineException("生成python脚本依赖模块文件失败!");
        }
    }

    /** 执行python脚本，成功返回执行结果；失败则返回Traceback信息 */
    private static PythonReturnValue doExecute(String pythonFile, List<Object> params) throws Exception {
        List<String> paramList = new ArrayList<>();
        paramList.add("python3");
        paramList.add(pythonFile);
        if (CollectionUtils.isNotEmpty(params)) {
            paramList.addAll(params.stream().map(String::valueOf).collect(Collectors.toList()));
        }
        ProcessBuilder processBuilder = new ProcessBuilder(paramList);
        Process process = processBuilder.start();
        int code = process.waitFor();
        log.info("执行python脚本resultCode = {}", code);
        if (code != 0) {
            List<String> errorInfo = FileStreamUtils.readInputStreamToString(process.getErrorStream());
            String errorInfoStr = String.join("\n", errorInfo);
            log.error("执行python脚本失败,errorInfo: {}", errorInfoStr);
//            PythonReturnValue.builder().code(code).returnValues(errorInfo).returnValue(errorInfo.get(0)).build();
            return PythonReturnValue.builder().code(code).returnValues(errorInfo).returnValue("执行python脚本失败,errorInfo："+ errorInfoStr).build();
        }
        List<String> lines = FileStreamUtils.readInputStreamToString(process.getInputStream());
        if (CollectionUtils.isEmpty(lines)) {
            log.warn("执行python脚本未打印结果,file={}", pythonFile);
//            return PythonReturnValue.builder().code(code).returnValue(Collections.emptyList()).build();
            return PythonReturnValue.builder().code(code).returnValue("执行python脚本未打印结果").build();
        }

        String output = lines.get(lines.size() - 1);
        log.info("执行python脚本={}, 最后一行打印结果={}", pythonFile, output);
        int len = output.length();

        List<String> returnValues = new ArrayList<>();
        if(output.length() == 0){
            returnValues.add(output);
            return PythonReturnValue.builder().code(code).returnValue(returnValues).returnValue(returnValues.get(0)).build();
        }
        if (output.charAt(0) == '(' && output.charAt(len-1) == ')') {
            String s = output.substring(1, len - 1);
            String[] arr = s.split(", ");
            for (String s1 : arr) {
                if (s1.charAt(0) == '\'' && s1.charAt(s1.length()-1) == '\'') {
                    s1 = s1.substring(1, s1.length()-1);
                }
                returnValues.add(s1);
            }
        } else {
            returnValues.add(output);
        }
        return PythonReturnValue.builder().code(code).returnValue(returnValues).returnValue(returnValues.get(0)).build();
    }

    /** 创建python脚本文件，若已经存在，则不创建，文件名格式: {id}_{更新时间戳}.py */
    private static void createPythonFile(String fileMark, String codeDetail) throws IOException {
        try{
            File dir = new File(PYTHON_FILE_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String filename = PYTHON_FILE_PATH + "/" + fileMark + ".py";
            File file = new File(filename);
            if (!file.exists()) {
                log.info("需要模块名={},已创建", filename);
                file.createNewFile();
                FileUtils.writeStringToFile(file, codeDetail, Charset.defaultCharset());
            }
        }catch (Exception e){
            log.error("创建python脚本文件失败: ", e);
            throw new HTestEngineException("创建python脚本文件失败"+e.getMessage());
        }

    }


    public static void main(String[] args) {

        long t1 = System.currentTimeMillis();
        String filemark = "1_1706171371234";
        String s = "# -*- coding: UTF-8 -*-\n" +
                "import time\n" +
                "import sys\n" +
                "\n" +
                "# 获取当前时间戳\n" +
                "def getCurrentTime():\n" +
                "\tprint(3333333333333)\n" +
                "\treturn str(round(time.time() * 1000))\n" +
                "\n" +
                "def subString(s, start, end):\n" +
                "\treturn s[start : end]\n" +
                "\n" +
                "p1 = sys.argv[1]\n" +
                "p2 = int(sys.argv[2])\n" +
                "p3 = int(sys.argv[3])\n" +
                "print(subString(p1, p2, p3))";
        List<Object> params = new ArrayList<>();
        params.add("shaw");
        params.add("0");
        params.add("3");
        PythonReturnValue result = execute(filemark, s, params,null);
        result.getReturnValues().forEach(System.out::println);
        long cost = System.currentTimeMillis() - t1;
        System.out.println(cost);

    }
}
