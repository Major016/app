package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.vo.CommonOptionVo;
import cn.caijiajia.htestconfig.configuration.Configs;
import cn.caijiajia.htestconfig.domain.ChatConversationMessage;
import cn.caijiajia.htestconfig.domain.ChatConversationSession;
import cn.caijiajia.htestconfig.dto.chat.req.ChatConversationSessionResetReq;
import cn.caijiajia.htestconfig.dto.chat.resp.ChatConversationMessageResp;
import cn.caijiajia.htestconfig.dto.chat.resp.ChatConversationSessionAndMessageResp;
import cn.caijiajia.htestconfig.dto.chat.resp.CommonMessageResp;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.ChatConversationMessageMapper;
import cn.caijiajia.htestconfig.mapper.ChatConversationSessionMapper;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import com.github.pagehelper.PageHelper;

@Service
public class ChatConversationSessionService {

    @Resource
    private Configs configs;

    @Resource
    private AppInfo appInfo;

    @Resource
    private ChatConversationSessionMapper chatConversationSessionMapper;

    @Resource
    private ChatConversationMessageMapper chatConversationMessageMapper;


    /**
     * 获取当前用户的会话信息
     * 
     * @param userName 用户名，如果为空则从线程本地变量获取
     * @return 包含会话信息和消息列表的响应对象
     * @throws HTestConfigException 当用户信息为空时抛出异常
     */
    public ChatConversationSessionAndMessageResp getCurrentConversationSession(String userName) {
        String currentUserName = StringUtils.isNotEmpty(userName) ? userName : ParameterThreadLocal.getName();
        String currentUserId = StringUtils.isNotEmpty(userName) ? userName : ParameterThreadLocal.getUid();

        // 参数校验：确保用户信息不为空
        if (StringUtils.isEmpty(currentUserName)) {
            throw new HTestConfigException("用户信息不能为空！");
        }
        // 查询当前用户的活跃会话
        ChatConversationSession dbCurrent = queryCurrentActiveSession(currentUserName);

        ChatConversationSessionAndMessageResp conversationSessionAndMessageResp = new ChatConversationSessionAndMessageResp();

        Map<String, List<CommonOptionVo>> commonConfigs = configs.getCommonConfig();
        String defaultModel = "";
        String defaultChatType = "";
        List<CommonOptionVo> chatTypeOptionVos = new ArrayList<>();
        List<CommonOptionVo> modelOptionVos = new ArrayList<>();
        if (commonConfigs != null && commonConfigs.get("chatType") != null) {
            chatTypeOptionVos = commonConfigs.get("chatType");
        }
        if (commonConfigs != null && commonConfigs.get("model") != null) {
            modelOptionVos = commonConfigs.get("model");
            conversationSessionAndMessageResp.setModelOptions(modelOptionVos);
        }
        if (Objects.isNull(dbCurrent)) {
            // 如果没有找到活跃会话，创建新的会话。默认模型为Deeps eek，类型为聊天
            defaultModel =  modelOptionVos.get(0).getValue();
            defaultChatType = chatTypeOptionVos.get(0).getValue();
            conversationSessionAndMessageResp = createNewConversationSession(currentUserName, defaultModel, defaultChatType);
        } else {
            // 如果找到活跃会话，获取会话信息和相关消息
            conversationSessionAndMessageResp = getExistingConversationSession(dbCurrent);
        }
        if (commonConfigs != null && commonConfigs.get("chatType") != null) {
            conversationSessionAndMessageResp.setChatTypeOptions(chatTypeOptionVos);
        }
        if (commonConfigs != null && commonConfigs.get("model") != null) {
            conversationSessionAndMessageResp.setModelOptions(modelOptionVos);
        }
        conversationSessionAndMessageResp.setUserName(currentUserName);
        conversationSessionAndMessageResp.setUserId(currentUserId);
        conversationSessionAndMessageResp.setEnv(String.valueOf(appInfo.getEnv()));
        return conversationSessionAndMessageResp;
    }

    /**
     * 查询当前用户的活跃会话
     * 
     * @param userName 用户名
     * @return 活跃的会话对象，如果没有则返回null
     */
    private ChatConversationSession queryCurrentActiveSession(String userName) {
        Condition<ChatConversationSession> condition = new Condition<>(ChatConversationSession.class);
        condition.and().andEqual(ChatConversationSession::getUserName, userName);
        condition.and().andEqual(ChatConversationSession::getIsCurrent, 1);
        return chatConversationSessionMapper.findOne(condition);
    }

    /**
     * 创建新的会话并返回响应对象
     * 
     * @param userName 用户名
     * @return 包含新会话信息的响应对象
     */
    private ChatConversationSessionAndMessageResp createNewConversationSession(String userName, String modelName, String chatType) {
        // 构建新的会话对象
        ChatConversationSession chatConversationSession = buildNewChatConversationSession(userName, modelName, chatType);
        
        // 保存到数据库
        chatConversationSessionMapper.save(chatConversationSession);
        
        // 构建响应对象
        ChatConversationSessionAndMessageResp response = new ChatConversationSessionAndMessageResp();
        BeanUtils.copyProperties(chatConversationSession, response);
        response.setMessages(new ArrayList<>());
        
        return response;
    }

    /**
     * 获取已存在会话的完整信息（包括消息列表）
     * 
     * @param dbCurrent 数据库中的会话对象
     * @return 包含会话信息和消息列表的响应对象
     */
    private ChatConversationSessionAndMessageResp getExistingConversationSession(ChatConversationSession dbCurrent) {
        if (dbCurrent == null) {
            throw new HTestConfigException("会话对象不能为空！");
        }
        
        // 复制会话基本信息
        ChatConversationSessionAndMessageResp response = new ChatConversationSessionAndMessageResp();
        BeanUtils.copyProperties(dbCurrent, response);
        
        // 查询并设置消息列表
        List<ChatConversationMessage> messageList = querySessionMessages(dbCurrent.getId());
        List<ChatConversationMessageResp> messageRespList = convertMessagesToResp(messageList);
        response.setMessages(messageRespList);
        
        return response;
    }

    /**
     * 将消息实体列表转换为响应对象列表
     * 
     * @param messageList 消息实体列表
     * @return 按ID从小到大排序的消息响应对象列表
     */
    private List<ChatConversationMessageResp> convertMessagesToResp(List<ChatConversationMessage> messageList) {
        if (CollectionUtils.isEmpty(messageList)) {
            return new ArrayList<>();
        }
        
        // 使用Stream API提高代码可读性和性能，并按ID从小到大排序
        return messageList.stream()
                .filter(Objects::nonNull) // 过滤空值
                .sorted(Comparator.comparing(ChatConversationMessage::getId)) // 按ID从小到大排序
                .map(this::convertSingleMessageToResp)
                .filter(Objects::nonNull) // 过滤转换后的空值
                .collect(Collectors.toList());
    }

    /**
     * 将单个消息实体转换为响应对象
     * 
     * @param message 消息实体
     * @return 消息响应对象
     */
    private ChatConversationMessageResp convertSingleMessageToResp(ChatConversationMessage message) {
        if (message == null) {
            return null;
        }
        
        ChatConversationMessageResp messageResp = new ChatConversationMessageResp();
        BeanUtils.copyProperties(message, messageResp);
        
        // 设置消息内容
        CommonMessageResp commonMessageResp = new CommonMessageResp();
        BeanUtils.copyProperties(message, commonMessageResp);
        messageResp.setMessage(commonMessageResp);
        
        return messageResp;
    }

    /**
     * 查询会话相关的消息列表
     * 
     * @param sessionId 会话ID
     * @return 按ID倒序排列的最近10条消息列表
     */
    private List<ChatConversationMessage> querySessionMessages(Long sessionId) {
        Condition<ChatConversationMessage> messageCondition = new Condition<>(ChatConversationMessage.class);
        messageCondition.and().andEqual(ChatConversationMessage::getSessionId, sessionId);
        
        // 设置排序提示：按ID倒序排列，最新的消息在前
        Hints<ChatConversationMessage> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);
        
        // 使用PageHelper限制查询结果数量为最近10条
        PageHelper.startPage(1, 30);
        
        return chatConversationMessageMapper.findAllByConditionHints(messageCondition, hints);
    }

    /**
     * 构建新的聊天会话对象
     * 
     * @param userName 用户名
     * @return 新创建的会话对象
     */
    private static ChatConversationSession buildNewChatConversationSession(String userName, String modelName, String chatType) {
        ChatConversationSession chatConversationSession = new ChatConversationSession();
        
        // 设置基本信息
        chatConversationSession.setUserName(userName);
        chatConversationSession.setUserId(StringUtils.isNotEmpty(ParameterThreadLocal.getUid()) ? ParameterThreadLocal.getUid() : userName);
        chatConversationSession.setIsCurrent(1);
        
        // 设置默认配置
        chatConversationSession.setModelName(modelName);
        chatConversationSession.setChatType(chatType);
        
        // 设置创建和更新信息
        chatConversationSession.setCreatedBy(userName);
        chatConversationSession.setUpdatedBy(userName);
        
        return chatConversationSession;
    }

    /**
     * 重置当前用户的会话
     * 将当前活跃会话标记为非活跃，并创建新的会话
     * 
     * @param req 重置会话请求对象，包含用户名等信息
     * @return 新创建的会话信息和消息列表
     * @throws HTestConfigException 当用户信息为空或重置失败时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public ChatConversationSessionAndMessageResp resetCurrentConversationSession(ChatConversationSessionResetReq req) {
        // 参数校验
        if (Objects.isNull(req)) {
            throw new HTestConfigException("重置会话请求参数不能为空！");
        }
        if (StringUtils.isEmpty(req.getChatType()) || StringUtils.isEmpty(req.getModelName())) {
            throw new HTestConfigException("重置会话的聊天类型及模型不能为空！");
        }
        
        // 获取当前用户名，优先使用请求中的用户名，否则从线程本地变量获取
        String currentUserName = StringUtils.isNotEmpty(req.getUserName()) ? req.getUserName() : ParameterThreadLocal.getName();
        
        // 验证用户名不为空
        if (StringUtils.isEmpty(currentUserName)) {
            throw new HTestConfigException("用户信息不能为空！");
        }
        
        // 查询当前活跃会话
        ChatConversationSession dbCurrent = queryCurrentActiveSession(currentUserName);
        
        // 如果存在活跃会话，则将其标记为非活跃
        if (Objects.nonNull(dbCurrent)) {
            deactivateCurrentSession(dbCurrent, currentUserName);
        }
        
        // 创建新的会话并返回
        return createNewConversationSession(currentUserName, req.getModelName(), req.getChatType());
    }

    /**
     * 将当前会话标记为非活跃状态
     * 
     * @param session 要停用的会话对象
     * @param updatedBy 更新操作人
     */
    private void deactivateCurrentSession(ChatConversationSession session, String updatedBy) {
        try {
            // 设置会话为非活跃状态
            session.setIsCurrent(0);
            session.setUpdatedBy(updatedBy);
            session.setUpdatedAt(null);
            // 更新数据库中的会话状态
            chatConversationSessionMapper.updateByPrimaryKey(session);
        } catch (Exception e) {
            // 记录错误日志并抛出业务异常
            throw new HTestConfigException("重置会话失败：" + e.getMessage());
        }
    }

    public Integer updateCurrentConversationSession(ChatConversationSessionResetReq req) {
        // 参数校验
        if (Objects.isNull(req)) {
            throw new HTestConfigException("重置会话请求参数不能为空！");
        }
        if (StringUtils.isEmpty(req.getChatType())) {
            throw new HTestConfigException("重置会话的聊天类型不能为空！");
        }

        // 获取当前用户名，优先使用请求中的用户名，否则从线程本地变量获取
        String currentUserName = StringUtils.isNotEmpty(req.getUserName()) ? req.getUserName() : ParameterThreadLocal.getName();

        // 验证用户名不为空
        if (StringUtils.isEmpty(currentUserName)) {
            throw new HTestConfigException("用户信息不能为空！");
        }

        // 查询当前活跃会话
        ChatConversationSession dbCurrent = queryCurrentActiveSession(currentUserName);
        dbCurrent.setUpdatedBy(currentUserName);
        dbCurrent.setUpdatedAt(null);
        dbCurrent.setChatType(req.getChatType());
        return chatConversationSessionMapper.updateByPrimaryKey(dbCurrent);
    }
}


