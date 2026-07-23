package cn.caijiajia.htestengine.utils;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 智能助手服务
 *
 * @ClassName AiAssistantUtils.java
 * @Author chenjincheng
 * @Version 1.0.0
 * @Description 智能助手工具类
 * @CreatedTime 2025年02月11日
 */
@Service
@Slf4j
public class AiAssistantUtils {

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * 执行指定的AI代理
     * <p>
     * 该方法通过调用AI代理服务来执行特定的代理(agent)，并传入输入信息
     * 它构建请求的URL，并将输入信息作为请求体的一部分发送
     *
     * @param agentId 代理的标识符，唯一标识要执行的代理
     * @param input   传入给代理的输入信息，用于处理特定的任务
     * @return 返回代理执行后的响应结果，结果的具体格式和内容取决于代理执行的结果
     */
    public String executeAgent(String agentId, String aiAgentUrl, Map<String, String> input) {
        // 根据代理ID构建代理请求的URL
        String url = String.format(aiAgentUrl, agentId);
        // 初始化请求体，使用HashMap来存储请求参数
        Map<String, Object> body = new HashMap<>();
        // 将输入信息添加到请求体中
        body.put("input", input);
        // 调用httpClientServiceTemplate的doPostJson方法，向指定的URL发送POST请求，发送请求体，并接收响应
        // 此处的null参数分别表示请求头、查询参数未设置，以及可能的其他请求配置
        log.info("执行AI代理，agentId={}, url={}, body={}", agentId, url, JSON.toJSONString(body));
        String httpRespStr = httpClientServiceTemplate.doPostJson("aiassistant", url, JSON.toJSONString(body), null, null);
        log.info("AI代理执行结果 httpRespStr={}", httpRespStr);
        //转为对象，提取output字段里的content字段。
        return JSON.parseObject(httpRespStr).getJSONObject("output").getString("content");
    }
}
