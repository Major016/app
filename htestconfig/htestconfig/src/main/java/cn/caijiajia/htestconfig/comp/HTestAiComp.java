package cn.caijiajia.htestconfig.comp;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.htestconfig.common.resp.TaskExecuteResp;
import cn.caijiajia.htestconfig.common.resp.WikiPageChildrenResp;
import cn.caijiajia.htestconfig.domain.TaskManagement;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTestAI组件
 * 负责与HTestAI服务进行交互，获取Wiki页面信息
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Service
@Slf4j
public class HTestAiComp {

    @Resource
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * Wiki页面存在性检查接口URL模板
     */
    private static final String WIKI_PAGE_EXIST_URL_TEMPLATE = "/htestai/api/v1/task/page/exist";
    
    /**
     * Wiki页面子节点接口URL模板
     */
    private static final String WIKI_PAGE_CHILDREN_URL_TEMPLATE = "/htestai/api/v1/task/page/children";


    private static final String TASK_EXECUTE_URL_TEMPLATE = "/htestai/api/v1/task/execution";

    /**
     * 检查Wiki页面是否存在
     * 
     * @param pageIds 页面ID，多个ID用逗号分隔，例如："3670539691" 或 "3670539691,369210993"
     * @return 存在的页面ID列表，如果获取失败或列表为空则返回空列表
     */
    public List<String> checkPageExist(String pageIds) {
        try {
            if (StringUtils.isEmpty(pageIds)) {
                return Collections.emptyList();
            }
            
            log.info("开始检查Wiki页面是否存在，页面ID：{}", pageIds);
            
            // 构建查询参数
            Map<String, String> queryParams = buildQueryParams(pageIds);
            
            // 发送HTTP请求
            String responseStr = sendGetRequest(WIKI_PAGE_EXIST_URL_TEMPLATE, queryParams);
            
            // 解析响应
            List<String> result = parseExistResponse(responseStr);
            
            log.info("成功检查Wiki页面存在性，共{}个页面存在", result.size());
            return result;
            
        } catch (Exception e) {
            log.error("检查Wiki页面存在性失败，页面ID：{}", pageIds, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取Wiki页面子节点
     * 
     * @param pageId 页面ID
     * @return Wiki页面子节点信息，如果获取失败则返回null
     */
    public WikiPageChildrenResp getPageChildren(String pageId) {
        try {
            if (StringUtils.isEmpty(pageId)) {
                log.warn("页面ID参数为空");
                return null;
            }
            
            log.info("开始获取Wiki页面子节点，页面ID：{}", pageId);
            
            // 构建请求体
            Map<String, Object> requestBody = buildChildrenRequestBody(pageId);
            
            // 发送HTTP请求
            String responseStr = sendPostRequest(requestBody);
            
            // 解析响应
            WikiPageChildrenResp result = parseChildrenResponse(responseStr);
            
            log.info("成功获取Wiki页面子节点，页面：{}", result);
            return result;
            
        } catch (Exception e) {
            log.error("获取Wiki页面子节点失败，页面ID：{}", pageId, e);
            return null;
        }
    }

    /**
     * 发送任务执行请求到 HTestAI
     *
     * @param task 本系统的任务对象
     * @return HTestAI 返回的任务执行结果
     */
    public TaskExecuteResp sendTaskExecuteRequests(TaskManagement task) {
        if (task == null) {
            log.warn("发送任务执行请求失败，task 为空");
            return null;
        }

        try {
            // 目前直接将 TaskManagement 整体透传给 HTestAI
            // 如果后续有专门的请求体结构，再单独封装 VO 进行转换
            String requestBodyStr = JSON.toJSONString(task);
            log.info("开始发送任务执行请求到 HTestAI，taskId：{}，请求体：{}", task.getId(), requestBodyStr);

            String responseStr = httpClientServiceTemplate.doPostJson(
                    "htestai",
                    TASK_EXECUTE_URL_TEMPLATE,
                    requestBodyStr,
                    null,
                    null
            );

            log.debug("收到任务执行响应：{}", responseStr);
            if (StringUtils.isEmpty(responseStr) || "{}".equals(responseStr.trim())) {
                log.warn("任务执行响应为空");
                return null;
            }

            TaskExecuteResp resp = JSON.parseObject(responseStr, TaskExecuteResp.class);
            if (resp == null) {
                log.warn("任务执行响应解析结果为空");
                return null;
            }

            if (Boolean.FALSE.equals(resp.getSuccess())) {
                log.warn("任务执行失败，taskId：{}，message：{}，task_id：{}",
                        task.getId(), resp.getMessage(), resp.getTask_id());
            } else {
                log.info("任务已提交异步执行，taskId：{}，htestai_task_id：{}，message：{}",
                        task.getId(), resp.getTask_id(), resp.getMessage());
            }

            return resp;
        } catch (Exception e) {
            log.error("发送任务执行请求到 HTestAI 失败，taskId：{}", task.getId(), e);
            return null;
        }
    }

    /**
     * 构建查询参数
     * 
     * @param pageIds 页面ID
     * @return 查询参数Map
     */
    private Map<String, String> buildQueryParams(String pageIds) {
        Map<String, String> params = new HashMap<>();
        params.put("page_ids", pageIds);
        return params;
    }

    /**
     * 构建子节点请求体
     * 
     * @param pageId 页面ID
     * @return 请求体Map
     */
    private Map<String, Object> buildChildrenRequestBody(String pageId) {
        Map<String, Object> body = new HashMap<>();
        body.put("page_id", pageId);
        return body;
    }

    /**
     * 发送GET请求
     * 
     * @param url URL路径
     * @param queryParams 查询参数
     * @return 响应字符串
     */
    private String sendGetRequest(String url, Map<String, String> queryParams) {
        // 使用doGet方法发送GET请求
        return httpClientServiceTemplate.doGet(
            "htestai",
                url,
                queryParams,
                null,
            null
        );
    }

    /**
     * 发送POST请求
     * 
     * @param requestBody 请求体
     * @return 响应字符串
     */
    private String sendPostRequest(Map<String, Object> requestBody) {
        String requestBodyStr = JSON.toJSONString(requestBody);
        log.debug("发送Wiki页面子节点请求，请求体：{}", requestBodyStr);

        return httpClientServiceTemplate.doPostJson(
            "htestai", 
            WIKI_PAGE_CHILDREN_URL_TEMPLATE, 
            requestBodyStr, 
            null,
            null
        );
    }

    /**
     * 解析存在性检查响应
     * 接口返回格式：["367053969"]，直接是字符串数组
     * 
     * @param responseStr 响应字符串
     * @return 存在的页面ID列表，如果解析失败或为空则返回空列表
     */
    private List<String> parseExistResponse(String responseStr) {
        log.debug("收到Wiki页面存在性检查响应：{}", responseStr);
        
        if (StringUtils.isEmpty(responseStr)) {
            log.debug("响应为空，返回空列表");
            return Collections.emptyList();
        }
        
        String trimmed = responseStr.trim();
        if ("{}".equals(trimmed) || "[]".equals(trimmed)) {
            log.debug("响应为空对象或空数组，返回空列表");
            return Collections.emptyList();
        }
        
        try {
            List<String> pageList = JSON.parseArray(responseStr, String.class);
            if (CollectionUtils.isEmpty(pageList)) {
                log.debug("解析后的页面ID列表为空");
                return Collections.emptyList();
            }
            log.debug("成功解析页面ID列表，共{}个页面", pageList.size());
            return pageList;
        } catch (Exception e) {
            log.error("解析Wiki页面存在性响应失败，响应内容：{}", responseStr, e);
            return Collections.emptyList();
        }
    }

    /**
     * 解析子节点响应
     * 
     * @param responseStr 响应字符串
     * @return Wiki页面子节点响应对象
     */
    private WikiPageChildrenResp parseChildrenResponse(String responseStr) {
        log.debug("收到Wiki页面子节点响应：{}", responseStr);
        if (StringUtils.isEmpty(responseStr) || "{}".equals(responseStr.trim())) {
            log.warn("Wiki页面子节点响应为空");
            return null;
        }
        return JSON.parseObject(responseStr, WikiPageChildrenResp.class);
    }

}

