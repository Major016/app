package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.mock.MockRespInfoReq;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.ApiRespInfo;
import cn.caijiajia.htestauto.dto.enums.MockChangeTypeEnum;
import cn.caijiajia.htestauto.dto.enums.MockInterfaceSourceEnum;
import cn.caijiajia.htestauto.dto.enums.MockReqSourceEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.*;
import cn.caijiajia.htestauto.utils.JinJavaDataFakerUtils;
import cn.caijiajia.htestauto.utils.MatchBodyRuleParser;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class StandardMockRuleRespService {

    @Resource
    private StandardMockRuleRespMapper standardMockRuleRespMapper;

    @Resource
    private StandardMockApplicationMapper standardMockApplicationMapper;

    @Resource
    private StandardMockInterfaceMapper standardMockInterfaceMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private StandardMockReplyLogMapper standardMockReplyLogMapper;

    @Resource
    private StandardMockSceneService standardMockSceneService;

    @Resource
    private AppInfo appInfo;

    @Resource
    private MockChangeLogService mockChangeLogService;

    @Resource
    private MockRespDataService mockRespDataService;


    public StandardMockRuleResp getStandardMockRuleRespDetail(Long id) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("场景ID不能为空！");
        }

        StandardMockRuleResp dbStandardMockRuleResp = this.getStandardMockRuleResp(id, null);
        if (Objects.isNull(dbStandardMockRuleResp)) {
            return new StandardMockRuleResp();
        } else {
            return dbStandardMockRuleResp;
        }
    }


    public Object getStandardApiResp(Long sceneId) {

        if (Objects.isNull(sceneId)) {
            throw new HTestAutoException("场景ID不能为空！");
        }

        //0、根据sceneId获取场景信息，得到source：0:API平台|1:自定义
        StandardMockSceneDetail standardMockSceneDetail = standardMockSceneService.getStandardMockSceneDetail(sceneId);
        if (Objects.isNull(standardMockSceneDetail)) {
            throw new HTestAutoException("该Mock场景不存在！");
        }
        //1、API平台
        if (standardMockSceneDetail.getSource() != 0) {
            throw new HTestAutoException("该Mock场景响应来源不是API平台！");
        }
        standardMockSceneDetail.getEntityId();
        standardMockSceneDetail.getEntityVersion();
        standardMockSceneDetail.getEntryId();

        /*
        //1.1 查询接口信息，获取entity_id
        StandardMockInterface mockInterfaceDetail = standardMockInterfaceService.getStandardMockInterfaceDetail(standardMockSceneDetail.getInterfaceId());
        if(Objects.isNull(mockInterfaceDetail)||StringUtils.isEmpty(mockInterfaceDetail.getEntityId())){
            throw new HTestAutoException("该Mock接口不存在！");
        }
        //1.2 根据entity_id查询到接口定义
        String entityId = mockInterfaceDetail.getEntityId();
        */

        return null;

    }

    public Long saveOrUpdateStandardMockRuleResp(Long id, StandardMockRuleResp req) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("场景ID不能为空！");
        }
        if (Objects.isNull(req)) {
            throw new HTestAutoException("应答参数不能为空！");
        }
        if (Objects.isNull(req.getId())) {
            // 新增
            StandardMockRuleResp dbStandardMockResp = this.getStandardMockRuleResp(id, null);
            if (Objects.nonNull(dbStandardMockResp)) {
                throw new HTestAutoException("该场景下已存在应答参数，请勿重复添加！");
            }
            req.setSceneId(id);
            req.setCreatedBy(ParameterThreadLocal.getName());
            req.setUpdatedBy(ParameterThreadLocal.getName());
            standardMockRuleRespMapper.save(req);
            //新增change_log记录
            mockChangeLogService.saveMockChangeLog(id, MockChangeTypeEnum.RESP.name(), null, JSON.toJSONString(req));
        } else {
            // 更新
            StandardMockRuleResp dbStandardMockResp = this.getStandardMockRuleResp(id, req.getId());
            if (Objects.isNull(dbStandardMockResp)) {
                throw new HTestAutoException("保存的应答参数不存在！");
            }
            //变更前应答参数
            String beforeValue = JSON.toJSONString(dbStandardMockResp);

            BeanUtils.copyProperties(req, dbStandardMockResp);
            req.setUpdatedAt(null);
            req.setUpdatedBy(ParameterThreadLocal.getName());
            standardMockRuleRespMapper.updateByPrimaryKey(dbStandardMockResp);
            //新增change_log记录
            mockChangeLogService.saveMockChangeLog(id, MockChangeTypeEnum.RESP.name(), beforeValue, JSON.toJSONString(req));
        }

        return req.getId();
    }

    public StandardMockRuleResp getStandardMockRuleResp(Long sceneId, Long id) {
        Condition<StandardMockRuleResp> condition = new Condition<>(StandardMockRuleResp.class);
        if (Objects.nonNull(id)) {
            condition.and().andEqual(StandardMockRuleResp::getId, id);
        }
        if (Objects.nonNull(sceneId)) {
            condition.and().andEqual(StandardMockRuleResp::getSceneId, sceneId);
        }
        // 未删除状态
        condition.and().andEqual(StandardMockRuleResp::getIsDel, 0);
        return standardMockRuleRespMapper.findOne(condition);
    }

    public List<StandardMockScene> getStandardMockScenes(List<Long> interfaceIds) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andIn(StandardMockScene::getInterfaceId, interfaceIds);
        // 查询未删除且已开启的
        condition.and().andEqual(StandardMockScene::getIsDel, 0);
        condition.and().andEqual(StandardMockScene::getSwitchFlag, 1);
        Hints<ConfAccountInfo> hints = new Hints<>();
        hints.addSort("rule_template", Direction.ASC);
        hints.addSort("updated_at", Direction.DESC);
        return standardMockSceneMapper.findAllByConditionHints(condition, hints);
    }

    public List<StandardMockInterface> getStandardMockInterfaces(Long applicationId) {
        Condition<StandardMockInterface> condition = new Condition<>(StandardMockInterface.class);
        condition.and().andEqual(StandardMockInterface::getApplicationId, applicationId);
        // 查询未删除且已开启的
        condition.and().andEqual(StandardMockInterface::getIsDel, 0);
        condition.and().andEqual(StandardMockInterface::getSwitchFlag, 1);
        return standardMockInterfaceMapper.findAllByCondition(condition);
    }

    public StandardMockApplication getStandardMockApplication(String appName, String env) {
        Condition<StandardMockApplication> condition = new Condition<>(StandardMockApplication.class);
        if (StringUtils.isNotEmpty(appName)) {
            condition.and().andEqual(StandardMockApplication::getAppName, appName);
        }
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(StandardMockApplication::getEnv, env);
        }
        // 查询未删除且已开启的
        condition.and().andEqual(StandardMockApplication::getIsDel, 0);
        condition.and().andEqual(StandardMockApplication::getSwitchFlag, 1);
        return standardMockApplicationMapper.findOne(condition);
    }

    public MockHeaderMapResp getStandardMockRespInfo(String req) throws InterruptedException {
        long start = System.currentTimeMillis();
        MockRespInfoReq mockRespReq = JSONObject.parseObject(req, MockRespInfoReq.class);
        MockHeaderMapResp mockHeaderMapResp = this.getMockRespBySceneId(mockRespReq.getAppName(), mockRespReq.getSceneId(), mockRespReq.getLogId(), mockRespReq.getEnv(), mockRespReq.getMockRespRequest(), MockReqSourceEnum.FEIGN.getType());
        long end = System.currentTimeMillis();
        log.info("[mockStarter]: getStandardMockRespInfo耗时:{}ms", end - start);
        return mockHeaderMapResp;
    }

    public MockHeaderMapResp getMockRespBySceneId(String appName, Long sceneId, Long logId, String env, MockRespRequest mockRespRequest, String sourceType) throws InterruptedException {
        StandardMockScene standardMockScene = standardMockSceneMapper.findByPrimaryKey(sceneId);
        return this.buildMockResp(logId, standardMockScene, mockRespRequest, sourceType);
    }

    private MockHeaderMapResp buildMockResp(Long logId, StandardMockScene standardMockScene, MockRespRequest mockRespRequest, String sourceType) throws InterruptedException {
        if (Objects.isNull(standardMockScene)) {
            throw new HTestAutoException("模拟场景不能为空");
        }

        StandardMockRuleResp standardMockRuleResp = this.getStandardMockRuleResp(standardMockScene.getId(), null);
        if (Objects.isNull(standardMockRuleResp)) {
            throw new HTestAutoException("未找到对应的模拟规则响应");
        }

        MockHeaderMapResp mockResp = new MockHeaderMapResp();

        // 处理超时
        handleTimeout(standardMockScene);

        // 设置响应状态码
        HttpStatus httpStatus = getHttpStatus(standardMockScene.getStatusCode());
        mockResp.setStatusCode(httpStatus);

        // 设置响应头
        // handleResponseHeaders(standardMockRuleResp, mockResp);
        if (Objects.nonNull(standardMockRuleResp.getHeader())) {
            mockResp.setHeader(standardMockRuleResp.getHeader());
        }

        // 设置响应体
        String respBody = standardMockRuleResp.getBody();

        //todo 当响应来源为API平台时，需要编译响应参数并组装响应体，然后返回
        if(MockInterfaceSourceEnum.API_CENTER.getCode().equals(standardMockScene.getSource())){
            ApiRespInfo apiRespData = mockRespDataService.getApiRespData(standardMockScene.getId(), mockRespRequest.getEnv(),mockRespRequest, sourceType);
            if(apiRespData==null||apiRespData.getRespText()==null){
                respBody=null;
            }else{
                respBody= apiRespData.getRespText();
            }
        }
        // 设置日志
        StandardMockReplyLog standardMockReplyLog = new StandardMockReplyLog();

        if (StringUtils.isBlank(respBody)) {
            mockResp.setReplyMsg(null);
            // 落日志
            if (Objects.nonNull(logId)) {
                standardMockReplyLog.setId(logId);
                standardMockReplyLog.setRespLog(JSONObject.toJSONString(mockResp));
                standardMockReplyLog.setUpdatedAt(null);
                standardMockReplyLogMapper.updateByPrimaryKey(standardMockReplyLog);
            }
            return mockResp;
        }

        // 提取响应体中的匹配规则， $BODY等，拼接成一个Map
        Map<String, Object> collectMatches = this.matchBodyRule(respBody, mockRespRequest, appInfo, sourceType);
        // 解析响应体，jinJava模版及 faker模版
        String jinJavaFakerResp = this.matchJinJavaFaker(respBody, collectMatches);
        mockResp.setReplyMsg(jinJavaFakerResp);
        // 落日志
        if (Objects.nonNull(logId)) {
            standardMockReplyLog.setId(logId);
            standardMockReplyLog.setRespLog(jinJavaFakerResp);
            standardMockReplyLog.setUpdatedAt(null);
            standardMockReplyLogMapper.updateByPrimaryKey(standardMockReplyLog);
        }
        return mockResp;
    }

    private Map<String, Object> matchBodyRule(String respBody, MockRespRequest mockRespRequest, AppInfo appInfo, String sourceType) {
        return MatchBodyRuleParser.parser(respBody, mockRespRequest, appInfo, sourceType);
    }

    private String matchJinJavaFaker(String respBody, Map<String, Object> collectMatches) {
        return JinJavaDataFakerUtils.render(respBody, collectMatches);
    }


    private void handleTimeout(StandardMockScene standardMockScene) throws InterruptedException {
        if (Objects.nonNull(standardMockScene.getTimeout()) && standardMockScene.getTimeout() > 0) {
            Thread.sleep(standardMockScene.getTimeout() * 1000);
        }
    }

//    private void handleResponseHeaders(StandardMockRuleResp standardMockRuleResp, MockHeaderMapResp mockResp) {
//        if (standardMockRuleResp == null || mockResp == null) {
//            throw new HTestAutoException("响应参数不能为空");
//        }
//
//        Map<String, String> headerMap = new HashMap<>();
//        String header = standardMockRuleResp.getHeader();
//
//        if (StringUtils.isBlank(header)) {
//            return;
//        }
//
//        try {
//            Map<String, String> parsedHeaders = JSONObject.parseObject(header, new TypeReference<Map<String, String>>() {});
//            if (parsedHeaders == null || parsedHeaders.isEmpty()) {
//                return;
//            }
//
//            // 过滤并添加有效的header
//            parsedHeaders.forEach((key, value) -> {
//                if (StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value)) {
//                    headerMap.put(key, value);
//                }
//            });
//
//            Map<String,String> respHeaderMap=new HashMap<>();
//            for(String key:mockResp.getHeader().keySet()){
//                respHeaderMap.put(key,mockResp.getHeader().getFirst(key));
//            }
//            mockLogRespV2.setHeader(respHeaderMap);
//
//            log.info("响应头: {}", headerMap);
//            mockResp.setHeader(headerMap);
//        } catch (Exception e) {
//            log.error("解析响应头异常: {}", header, e);
//        }
//    }

    public HttpStatus getHttpStatus(Integer statusCode) {
        if (Objects.isNull(statusCode)) {
            return HttpStatus.OK;
        }

        if (statusCode < 200) {
            throw new HTestAutoException("状态码不合法: " + statusCode);
        }

        return Arrays.stream(HttpStatus.values())
                .filter(status -> status.value() == statusCode)
                .findFirst()
                .orElseThrow(() -> new HTestAutoException("状态码不合法: " + statusCode));
    }

    public Integer saveRespHeader(Long id, StandardMockRuleResp req) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("规则ID不能为空！");
        }
        if (Objects.isNull(req)) {
            throw new HTestAutoException("请求参数不能为空！");
        }
        Condition<StandardMockRuleResp> condition = new Condition<>(StandardMockRuleResp.class);
        condition.and().andEqual(StandardMockRuleResp::getSceneId, id);
        StandardMockRuleResp dbStandardMockRuleResp = standardMockRuleRespMapper.findOne(condition);
        if (Objects.isNull(dbStandardMockRuleResp)) {
            StandardMockRuleResp standardMockRuleResp = new StandardMockRuleResp();
            standardMockRuleResp.setHeader(req.getHeader());
            standardMockRuleResp.setSceneId(id);
            standardMockRuleResp.setCreatedBy(ParameterThreadLocal.getName());
            standardMockRuleResp.setUpdatedBy(ParameterThreadLocal.getName());

            //新增change_log记录
            mockChangeLogService.saveMockChangeLog(id, MockChangeTypeEnum.RESP.name(), null, JSON.toJSONString(req));
            return standardMockRuleRespMapper.save(standardMockRuleResp);
        }

        StandardMockRuleResp standardMockRuleResp = new StandardMockRuleResp();
        standardMockRuleResp.setHeader(req.getHeader());
        standardMockRuleResp.setId(dbStandardMockRuleResp.getId());
        standardMockRuleResp.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockRuleResp.setUpdatedAt(null);

        //新增change_log记录
        mockChangeLogService.saveMockChangeLog(id, MockChangeTypeEnum.RESP.name(), JSON.toJSONString(dbStandardMockRuleResp), JSON.toJSONString(req));

        return standardMockRuleRespMapper.updateByPrimaryKey(standardMockRuleResp);
    }

    public List<StandardMockRuleResp> getTenMinMockRuleRespList() {

        //获取当前时间，秒为0
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        Condition<StandardMockRuleResp> condition = new Condition<>(StandardMockRuleResp.class);

        //15:20 [15:10:00-15:20:00)
        //15:30 [15:20:00-15:30:00)
        condition.and().andGreaterThanEqual(StandardMockRuleResp::getUpdatedAt, now.minusMinutes(10));
        condition.and().andLessThan(StandardMockRuleResp::getUpdatedAt, now);

        Hints<StandardMockRuleResp> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        //当前时间十分钟内修改的 响应参数变更通知
        return standardMockRuleRespMapper.findAllByConditionHints(condition,hints);

    }


}
