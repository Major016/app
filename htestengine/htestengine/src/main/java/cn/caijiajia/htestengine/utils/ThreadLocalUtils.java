package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import org.apache.commons.collections.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
public class ThreadLocalUtils {

    private ThreadLocalUtils() {}

    private static final ThreadLocal<Map<Integer, Long[]>> runTimeThreadLocal = new ThreadLocal<>();

    private static final ThreadLocal<Map<Integer, Object>> resultThreadLocal = new ThreadLocal<>();

    private static final ThreadLocal<Map<Integer, Exception>> exceptionThreadLocal = new ThreadLocal<>();

    private static final ThreadLocal<Map<Integer, Exception>> saveExceptionThreadLocal = new ThreadLocal<>();

    private static final ThreadLocal<List<ApiCaseRespActualParam>> inputActualParamListThreadLocal = new ThreadLocal<>();

    public static void setStartTimeThreadLocal(Integer type, Long startTime) {
        Map<Integer, Long[]> map = runTimeThreadLocal.get();
        if (map == null || map.isEmpty()) {
            map = new HashMap<>();
        }
        Long[] runTime = new Long[2];
        runTime[0] = startTime;
        map.put(type, runTime);
        runTimeThreadLocal.set(map);
    }

    public static void setEndTimeThreadLocal(Integer type, Long endTime) {
        Map<Integer, Long[]> map = runTimeThreadLocal.get();
        Long[] runTime = map.get(type);
        runTime[1] = endTime;
        map.put(type, runTime);
        runTimeThreadLocal.set(map);
    }

    public static Long[] getRunTimeThreadLocal(Integer type) {
        Map<Integer, Long[]> map = runTimeThreadLocal.get();
        return map.get(type);
    }

    public static void removeRunTimeThreadLocal() {
        runTimeThreadLocal.remove();
    }
    public static void setInputActualParamThreadLocal(List<ApiCaseRespActualParam> list) {
        List<ApiCaseRespActualParam> inputList = inputActualParamListThreadLocal.get();
        if (CollectionUtils.isEmpty(inputList)) {
            inputList = new ArrayList<>();
        }

        inputList.addAll(list);
        inputActualParamListThreadLocal.set(inputList);
    }
    public static List<ApiCaseRespActualParam> getInputActualParamThreadLocal() {
        List<ApiCaseRespActualParam> inputList = inputActualParamListThreadLocal.get();
        if (CollectionUtils.isEmpty(inputList)) {
            return null;
        }
        return inputList;
    }
    public static void setResultThreadLocal(Integer type, Object object) {
        Map<Integer, Object> map = resultThreadLocal.get();
        if (map == null || map.isEmpty()) {
            map = new HashMap<>();
        }
        map.put(type, object);
        resultThreadLocal.set(map);
    }

    public static Object getResultThreadLocal(Integer type) {
        Map<Integer, Object> map = resultThreadLocal.get();
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(type);
    }

    public static void removeResultThreadLocal() {
        resultThreadLocal.remove();
    }

    public static void removeActualParamListThreadLocal() {
        inputActualParamListThreadLocal.remove();
    }
    public static void setExceptionThreadLocal(Integer type, Exception exception) {
        Map<Integer, Exception> map = exceptionThreadLocal.get();
        if (map == null || map.isEmpty()) {
            map = new HashMap<>();
        }
        map.put(type, exception);
        exceptionThreadLocal.set(map);
    }

    public static Exception getExceptionThreadLocal(Integer type) {
        Map<Integer, Exception> map = exceptionThreadLocal.get();
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(type);
    }

    public static void removeExceptionThreadLocal() {
        exceptionThreadLocal.remove();
    }

    public static void setSaveExceptionThreadLocal(Integer type, Exception saveException) {
        Map<Integer, Exception> map = saveExceptionThreadLocal.get();
        if (map == null || map.isEmpty()) {
            map = new HashMap<>();
        }
        map.put(type, saveException);
        saveExceptionThreadLocal.set(map);
    }

    public static Exception getSaveExceptionThreadLocal(Integer type) {
        Map<Integer, Exception> map = saveExceptionThreadLocal.get();
        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(type);
    }

    public static void removeSaveExceptionThreadLocal() {
        saveExceptionThreadLocal.remove();
    }
}
