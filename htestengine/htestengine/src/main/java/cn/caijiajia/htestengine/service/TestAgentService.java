package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.req.AgentHeartbeatExceptionInfo;
import cn.caijiajia.htestauto.common.vo.TestAgentVO;
import cn.caijiajia.htestengine.common.req.MockSceneSwitchReq;
import cn.caijiajia.htestengine.common.req.ProxySitApiReq;
import cn.caijiajia.htestengine.common.resp.ApplicationWhiteListResp;
import cn.caijiajia.htestengine.common.resp.CommonHttpResp;
import cn.caijiajia.htestengine.common.vo.AgentRunVo;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.*;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/30 17:14
 **/
@Service
@Slf4j
public class TestAgentService {

    @Autowired
    private TestAgentMapper testAgentMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private StandardMockRuleRespMapper standardMockRuleRespMapper;

    @Resource
    private StandardMockApplicationMapper standardMockApplicationMapper;

    @Resource
    private StandardMockInterfaceMapper standardMockInterfaceMapper;

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.api.url}")
    private String proxyApiUrl;

    @Autowired
    private Configs configs;

    @Autowired
    private HTestAutoService hTestAutoService;

    public List<TestAgent> getAll() {
        return testAgentMapper.findAll();
    }

    public TestAgent getById(Long id) {
        return testAgentMapper.findByPrimaryKey(id);
    }

    public void add(TestAgent testAgent) {

        //login_name 当前登录账号
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        condition.and().andEqual(TestAgent::getLoginName, testAgent.getLoginName());
        if(testAgentMapper.findOne(condition)!=null){
            throw new HTestEngineException("当前登录账号已存在");
        }
        testAgentMapper.save(testAgent);
    }
    public void update(TestAgent testAgent) {
        testAgent.setUpdatedAt(null);
        testAgentMapper.updateByPrimaryKey(testAgent);
    }
    public void delete(Long id) {
        testAgentMapper.deleteByPrimaryKey(id);
    }

    /** 根据登录名获取当前用户名 */
    public TestAgent getByLoginName(String loginName) {
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        condition.and().andEqual(TestAgent::getLoginName, loginName);
        return testAgentMapper.findOne(condition);
    }

    public TestAgent getOneByAddressAndPort(String ipAddress,String ipPort) {
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        condition.and().andEqual(TestAgent::getIpAddress, ipAddress);
        condition.and().andEqual(TestAgent::getIpPort, ipPort);
        return testAgentMapper.findOne(condition);
    }

    public TestAgent getOneByGroupStatus(Integer group, Integer status) {
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        if(group != null){
            condition.and().andEqual(TestAgent::getGroup, group);
        }
        if(status != null){
            condition.and().andEqual(TestAgent::getStatus, status);
        }
        return testAgentMapper.findOne(condition);
    }

    public void register(TestAgent testAgent) {
        if (StringUtils.isEmpty(testAgent.getLoginName())) {
            log.info("Agent注册失败，登录名不能为空！");
            return;
        }
        TestAgent oldAgent = getByLoginName(testAgent.getLoginName());
        if (Objects.isNull(oldAgent)) {
            testAgentMapper.save(testAgent);
        } else {
            oldAgent.setStatus(testAgent.getStatus());
            oldAgent.setIpAddress(testAgent.getIpAddress());
            oldAgent.setIpPort(testAgent.getIpPort());
            oldAgent.setGroup(testAgent.getGroup());
            oldAgent.setUpdatedAt(null);
            testAgentMapper.updateByPrimaryKey(oldAgent);
        }
    }


    /**
     * 检测agent的心跳状态
     */
    public void checkAgentHeartbeat() throws IOException {

        // 获取所有agent
        List<TestAgent> agentList = getAll();
        AgentRunVo agentRunVo = configs.getAgentMonitorHeartbeatConfig();
        if(agentList ==null||Objects.isNull(agentRunVo)){
            return;
        }
        Map<String, String> header = new HashMap<>();
        header.put("Content-Type", "application/json;charset=utf-8");

        for (TestAgent agent : agentList) {

            Integer responseCode = null;
            String proxyApiExceptionMessage = null;

            //离线状态的agent不在检测心跳
            if(agent.getStatus().equals(0)){
                continue;
            }

            try{
                if ("prod".equals(appEnv)) {
                    ProxySitApiReq req = new ProxySitApiReq();
                    req.setHost(agent.getIpAddress() + ":" + agent.getIpPort());
                    req.setPath(agentRunVo.getPath());
                    req.setMethod(agentRunVo.getMethod());
                    req.setHeaders(header);
                    req.setBody("ping");
                    String proxyResp = HttpClientUtils.doPostJson(proxyApiUrl, null, null, JSON.toJSONString(req));
                    CommonHttpResp commonHttpResp = JSON.parseObject(proxyResp, CommonHttpResp.class);
                    responseCode = commonHttpResp.getHttpCode();
                    proxyApiExceptionMessage = commonHttpResp.getExceptionMessage();
                    log.info("prod-检测agent心跳response： {}", JSON.toJSONString(commonHttpResp));
                }else {
                    log.info("sit环境,直接开始调用agent接口检测心跳, url: {}", agent.getIpAddress() + ":" + agent.getIpPort());
                    Response response = HttpClientUtils.request(agent.getIpAddress() + ":" +agent.getIpPort(), agentRunVo.getPath(),
                            agentRunVo.getMethod(), header, null,  "ping");
                    log.info("sit-检测agent心跳response： {},{}", JSON.toJSONString(response),response.toString());
                    responseCode = response.code();
                }

                //sit环境异常直接抛出，prod环境接口转发时异常捕获了
                if ("prod".equals(appEnv) && StringUtils.isNotEmpty(proxyApiExceptionMessage)) {
                    throw new HTestEngineException("接口调用出错:" + proxyApiExceptionMessage);
                }

                if(responseCode == null || responseCode != 200){

                    if(agent.getStatus().equals(0)){
                        //原本就是离线状态则不处理，
                        continue;
                    }
                    //设置为离线状态，并发送钉钉通知
                    agent.setStatus(0);
                    testAgentMapper.updateByPrimaryKey(agent);

                    AgentHeartbeatExceptionInfo req=new AgentHeartbeatExceptionInfo();
                    req.setTestAgent(JSON.parseObject(JSON.toJSONString(agent), TestAgentVO.class));
                    List<String> owners = configs.getDingTalkOwnerConfig();
                    if(CollectionUtils.isEmpty(owners)){
                        continue;
                    }
                    req.setOwners(owners);
                    //发送通知
                    hTestAutoService.sendAgentExceptionDingTalk(req);
                }

            }catch (Exception e){

                //接口调用出错:Failed to connect to /172.19.10.3:5020
                log.error("异常信息:{}",e);
                if(agent.getStatus().equals(0)){
                    //原本就是离线状态则不处理
                    continue;
                }
                //设置为离线状态，并发送钉钉通知
                agent.setStatus(0);
                agent.setUpdatedAt(null);
                testAgentMapper.updateByPrimaryKey(agent);

                AgentHeartbeatExceptionInfo req=new AgentHeartbeatExceptionInfo();
                req.setTestAgent(JSON.parseObject(JSON.toJSONString(agent), TestAgentVO.class));
                List<String> owners = configs.getDingTalkOwnerConfig();
                if(CollectionUtils.isEmpty(owners)){
                    continue;
                }
                req.setOwners(owners);
                //发送通知
                hTestAutoService.sendAgentExceptionDingTalk(req);

            }

        }
    }

    /**
     * Mock开关
     */
    public void switchMockScene(MockSceneSwitchReq mockSceneSwitchReq) {
        if (Objects.isNull(mockSceneSwitchReq)) {
            throw new HTestEngineException("请求参数不能为空！");
        }
        if (Objects.isNull(mockSceneSwitchReq.getSceneId())) {
            throw new HTestEngineException("场景ID不能为空");
        }
        if (Objects.isNull(mockSceneSwitchReq.getSwitchFlag())) {
            throw new HTestEngineException("场景开关不能为空");
        }
        if (StringUtils.isEmpty(mockSceneSwitchReq.getUpdatedBy())) {
            throw new HTestEngineException("更新人不能为空！");
        }
        log.info("场景ID-{}, 开关-{}, 更新人-{}", mockSceneSwitchReq.getSceneId(), mockSceneSwitchReq.getSwitchFlag(), mockSceneSwitchReq.getUpdatedBy());
        StandardMockScene findStandardMockScene = standardMockSceneMapper.findByPrimaryKey(mockSceneSwitchReq.getSceneId());
        if (Objects.isNull(findStandardMockScene)) {
            throw new HTestEngineException("场景不存在");
        }
        findStandardMockScene.setSwitchFlag(mockSceneSwitchReq.getSwitchFlag());
        findStandardMockScene.setUpdatedBy(mockSceneSwitchReq.getUpdatedBy());
        findStandardMockScene.setUpdatedAt(null);
        standardMockSceneMapper.updateByPrimaryKey(findStandardMockScene);
        if (StringUtils.isNotEmpty(mockSceneSwitchReq.getRespBody())) {
            Condition<StandardMockRuleResp> condition = new Condition<>(StandardMockRuleResp.class);
            condition.and().andEqual(StandardMockRuleResp::getSceneId, mockSceneSwitchReq.getSceneId());
            StandardMockRuleResp findDbRuleResp = standardMockRuleRespMapper.findOne(condition);
            if (Objects.nonNull(findDbRuleResp)) {
                findDbRuleResp.setBody(mockSceneSwitchReq.getRespBody());
                findDbRuleResp.setUpdatedBy(findDbRuleResp.getUpdatedBy());
                findDbRuleResp.setUpdatedAt(null);
                standardMockRuleRespMapper.updateByPrimaryKey(findDbRuleResp);
            }
        }
    }

    public Map<String, List<String>> getApplicationWhiteList(String env) {
        Map<String, List<String>> resp = new HashMap<>();

        // 获取所有未删除的应用
        Condition<StandardMockApplication> condition = new Condition<>(StandardMockApplication.class);
        condition.and().andEqual(StandardMockApplication::getIsDel, 0);
        condition.and().andEqual(StandardMockApplication::getEnv, env);
        List<StandardMockApplication> applications = standardMockApplicationMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(applications)) {
            return resp;
        }

        // 获取应用ID列表
        List<Long> applicationIds = applications.stream()
                .map(StandardMockApplication::getId)
                .collect(Collectors.toList());

        // 获取所有相关的接口
        Condition<StandardMockInterface> conditionInterface = new Condition<>(StandardMockInterface.class);
        conditionInterface.and().andEqual(StandardMockInterface::getIsDel, 0);
        conditionInterface.and().andIn(StandardMockInterface::getApplicationId, applicationIds);
        List<StandardMockInterface> interfaces = standardMockInterfaceMapper.findAllByCondition(conditionInterface);

        if (CollectionUtils.isEmpty(interfaces)) {
            return resp;
        }

        // 按应用ID分组接口，提高查找效率
        Map<Long, List<StandardMockInterface>> interfaceMap = interfaces.stream()
                .collect(Collectors.groupingBy(StandardMockInterface::getApplicationId));

        // 构建结果
        applications.forEach(application -> {
            List<String> interfaceWhiteList = interfaceMap.getOrDefault(application.getId(), Collections.emptyList())
                    .stream()
                    .map(interfaceItem -> interfaceItem.getUrl() + "_" + interfaceItem.getMethod())
                    .collect(Collectors.toList());
            resp.put(application.getName(), interfaceWhiteList);
        });

        return resp;
    }
}
