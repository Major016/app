package cn.caijiajia.htestengine.controller;

import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestengine.common.req.DebugScriptReq;
import cn.caijiajia.htestengine.common.req.ProxySitApiReq;
import cn.caijiajia.htestengine.common.resp.CommonHttpResp;
import cn.caijiajia.htestengine.common.vo.ExecuteDbVO;
import cn.caijiajia.htestengine.common.vo.ExecutePythonVO;
import cn.caijiajia.htestengine.core.ExecutePythonUtils;
import cn.caijiajia.htestengine.core.ExecuteService;
import cn.caijiajia.htestengine.core.JythonExecuteUtils;
import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import cn.caijiajia.htestengine.utils.JdbcUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Headers;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@RestController
@Slf4j
public class ExecuteEntryController {

    @Resource
    private ExecuteService executeService;

    /** 执行用例 */
    @PostMapping("/entry/run/case")
    public void executeCase(@RequestBody List<TriggerRunDTO> triggerRunDTO) {
        log.info("接收到执行用例: {}", JSON.toJSONString(triggerRunDTO));
        executeService.executeCase(triggerRunDTO);
    }

    /** 执行数据库操作 */
    @PostMapping("/entry/run/db")
    public JSONArray executeDb(@RequestBody ExecuteDbVO dbVO) {
        try {
            log.info("转发到sit环境，执行数据库操作，sql, {}",dbVO.getScript());
            return JdbcUtils.executeSQL(dbVO.getUrl(), dbVO.getDbName(), dbVO.getUsername(), dbVO.getPassword(),
                    dbVO.getScript(), dbVO.getFields());
        } catch (Exception e) {
            log.warn("查询数据库出错, {}", e.getMessage());
            throw new CjjClientException(500,  e.getMessage());
        }
    }

    /** 调试python脚本 */
    @PostMapping("/debug/script")
    public PythonReturnValue debugPythonScript(@RequestBody DebugScriptReq req) {
        String functionName = req.getFunctionName();
        if (StringUtils.isEmpty(req.getFunctionName())) {
            //TODO 自动从codeDetail中解析中方法名
        }
        List<String> params = req.getParams();
        List<Object> paramObjects = params.stream().map(Object.class::cast).collect(Collectors.toList());
        return JythonExecuteUtils.execute(req.getCodeDetail(), functionName, paramObjects);
    }

    /**
     * 执行python脚本的操作
     * @param pythonVO
     * @return
     */
    @PostMapping("/entry/run/python")
    public PythonReturnValue executePythonScript(@RequestBody ExecutePythonVO pythonVO) {
        try {
            log.info("转发到sit环境，执行python脚本的操作，python脚本, {}",pythonVO.getCodeDetail());
            return ExecutePythonUtils.execute(pythonVO.getFileMark(), pythonVO.getCodeDetail(), pythonVO.getParams(), pythonVO.getFileMarkAndModuleCodeMap());
        } catch (Exception e) {
            log.warn("执行python脚本出错, {}", e.getMessage());
            throw new CjjClientException(500, "执行python脚本出错," + e.getMessage());
        }
    }

    /**
     * 异步-执行python脚本的操作
     */
    @PostMapping("/entry/async/run/python")
    public PythonReturnValue asyncExecutePythonScript(@RequestBody ExecutePythonVO pythonVO) {
        try {
            log.info("转发到sit环境，异步-执行python脚本的操作，python脚本, {}",pythonVO.getCodeDetail());
            return executeService.asyncExecutePythonScript(pythonVO);
        } catch (Exception e) {
            log.warn("转发到sit环境请求出错, {}", e.getMessage());
            throw new CjjClientException(500, "转发到sit环境请求出错," + e.getMessage());
        }
    }

    /** sit接口转发 */
    @PostMapping("/entry/api/proxy")
    public CommonHttpResp proxySitApi(@RequestBody ProxySitApiReq req) {

        log.info("接收到api转发调用,host:{}, path:{}, method: {}", req.getHost(), req.getPath(), req.getMethod());
        Request request = HttpClientUtils.buildHttpRequest(req.getHost(), req.getPath(), req.getMethod(),
                req.getHeaders(), req.getQueryParam(), req.getBody());
        try {
            CommonHttpResp commonHttpResp = new CommonHttpResp();
            Response response = HttpClientUtils.basicRequest(request);

            commonHttpResp.setHttpCode(response.code());
            commonHttpResp.setRespText(response.body().string());

            Headers responseHeaders = response.headers();
            Set<String> headNames = responseHeaders.names();
            List<String> headNameList = new ArrayList<>(headNames);
            Map<String, String> responseHeaderMap = new HashMap<>(headNames.size());
            headNameList.forEach(headName -> responseHeaderMap.put(headName, responseHeaders.get(headName)));

            commonHttpResp.setResponseHeaders(responseHeaderMap);
            return commonHttpResp;

        } catch (Exception e) {
            log.error(String.format("接口调用出错,host:%s, path:%s, method:%s", req.getHost(), req.getPath(),
                    req.getMethod()), e);
            CommonHttpResp commonHttpResp = new CommonHttpResp();
            commonHttpResp.setExceptionMessage(e.getMessage());
            return commonHttpResp;
        }
    }
}
