package cn.caijiajia.htestauto.service;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.htestauto.common.req.DingTalkMsgReq;
import cn.caijiajia.htestauto.common.vo.DingTalkRobotConfigVo;
import cn.caijiajia.htestauto.common.vo.NoticeMsgTemplateVo;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.utils.HttpClientUtils;
import cn.caijiajia.htestauto.utils.MyStringUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.response.OapiRobotSendResponse;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/24 18:24
 */
@Slf4j
@Service
public class DingTalkService {
        @Resource
        private RedisUtils redisClient;

        @Resource
        private InnerSsoCacheService innerSsoService;

        @Autowired
        private Configs configs;

        @Autowired
        HttpClientServiceTemplate httpClientServiceTemplate;

        /**
         * 钉钉token的header
         */
        public static final String DINGTALK_TOKEN_HEADER = "x-acs-dingtalk-access-token";

        public static final String EGRESS_GATEWAY = "egressgateway";

        public static final String MSG_SEND_PATH = "/%s/v1.0/robot/oToMessages/batchSend";

        private final static String GET_TOKEN_PATH = "/gettoken";

        /**
         * 钉钉机器人发送消息的token
         */
        public static final String HTESTAUTO_DINGDING_TALK_ROBOT_TOKEN_KEY = "htestauto:dingding:talk:robot:token:key";

        public void sengGroupMarkdownMessage(String msgTemplate, Map<String, Object> params, String accessTokenUrl) {
            try {
                DingTalkClient client = new DefaultDingTalkClient(accessTokenUrl);
                OapiRobotSendRequest request = new OapiRobotSendRequest();
                //替换模板变量
                String msg = MyStringUtils.replaceByMap(msgTemplate, params);
                log.info("发送钉钉消息内容:{}", msg);
                request.setMsgtype("markdown");
                request.setMarkdown(msg);
                OapiRobotSendResponse response = client.execute(request);
                log.info("发送钉钉消息结果:{}", JSON.toJSONString(response));
            } catch (Exception err) {
                log.error("发送钉钉消息失败,{}", ExceptionUtils.getStackTrace(err));
                throw new CjjClientException(-1, "fail");
            }
        }


        /**
         * 发送钉钉私聊机器人消息
         *
         * @param msgType 通知消息模板
         * @param userId      用户列表
         * @param params      参数列表
         */
        @Async("asyncTask")
        public void sendMessageByRobot(String msgType, String userId, Map<String, Object> params) {
            try {
                String dingTalkId = configs.getDingTalkTestId();
                if (StringUtils.isBlank(dingTalkId)) {
                    dingTalkId = innerSsoService.getDingTalk(userId);
                }
                //通知模板
                DingTalkRobotConfigVo dingTalkRobotConfigVo = configs.getDingTalkRobotConfig();
                String msgTemplate = getNoticeMsgTemplate(msgType, params);
                if (StringUtils.isBlank(msgTemplate)) {
                    log.warn("机器人发送通知未匹配到通知模板，msgTye:{}, 参数：{}", msgType, params);
                    return;
                }
                //替换模板变量
                String content = MyStringUtils.replaceByMap(msgTemplate, params);
                log.info("发送钉钉消息内容{}", content);
                Map<String, String> header = Maps.newHashMap();
                header.put(DINGTALK_TOKEN_HEADER, getAccessToken());
                DingTalkMsgReq request = DingTalkMsgReq.builder()
                        .robotCode(dingTalkRobotConfigVo.getRobotCode())
                        .msgKey(dingTalkRobotConfigVo.getMsgKey())
                        .userIds(ImmutableList.of(dingTalkId))
                        .msgParam(content)
                        .build();
                String response = httpClientServiceTemplate.doPostJson(EGRESS_GATEWAY, String.format(MSG_SEND_PATH, dingTalkRobotConfigVo.getDingtalkUrl()), JSON.toJSONString(request), header, HttpMediaTypeConstant.MEDIA_TYPE_JSON);
                log.info("发送钉钉机器人消息返回结果{}", JSONObject.toJSON(response));
            } catch (Exception e) {
                log.error("发送钉钉机器人消息异常", e);
            }
        }

        private String getAccessToken() throws Exception {
            try {
                if (StringUtils.isNotBlank(redisClient.getKeyValue(HTESTAUTO_DINGDING_TALK_ROBOT_TOKEN_KEY))) {
                    return redisClient.getKeyValue(HTESTAUTO_DINGDING_TALK_ROBOT_TOKEN_KEY);
                }
                DingTalkRobotConfigVo dingTalkRobotConfigVo = configs.getDingTalkRobotConfig();
                Map<String, String> params = new HashMap<>();
                params.put("appkey", dingTalkRobotConfigVo.getAppKey());
                params.put("appsecret", dingTalkRobotConfigVo.getAppSecret());
                String response = httpClientServiceTemplate.doGet(EGRESS_GATEWAY, dingTalkRobotConfigVo.getDingtalkUrl() + GET_TOKEN_PATH, params, null, HttpMediaTypeConstant.MEDIA_TYPE_JSON);
                JSONObject resp = JSONObject.parseObject(response);
                if (resp.getInteger("errcode") == 0) {
                    redisClient.setKeyValue(HTESTAUTO_DINGDING_TALK_ROBOT_TOKEN_KEY, resp.getString("access_token"), 1L, TimeUnit.HOURS);
                    return resp.getString("access_token");
                } else {
                    throw new CjjClientException(1001, "获取token失败");
                }

            } catch (Exception err) {
                log.error("发送钉钉消息获取token失败,{}", ExceptionUtils.getStackTrace(err));
                throw new CjjClientException(-1, "fail");
            }
        }

    /**
     * 匹配消息模板
     *
     * @param msgType 消息类型
     * @param params  参数
     * @return 消息模板
     */
    private String getNoticeMsgTemplate(String msgType, Map<String, Object> params) {
        Map<String, Object> paramNew = params.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> String.valueOf(e.getValue())));
        List<NoticeMsgTemplateVo> templateList = configs.getDingTalkNoticeTemplate().get(msgType);
        Optional<NoticeMsgTemplateVo> optional = templateList.stream().filter(template -> {
            //无表达式
            if (StringUtils.isBlank(template.getExpression())) {
                return true;
            }
            //表达式匹配结果为true
            if ((Boolean) AviatorEvaluator.execute(template.getExpression(), paramNew, true)) {
                return true;
            }
            return false;
        }).findFirst();
        if (!optional.isPresent()) {
            return StringUtils.EMPTY;
        }
        return optional.get().getTemplate();
    }
}
