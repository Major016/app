package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.ChatConversationMessage;
import cn.caijiajia.htestconfig.dto.chat.req.ChatConversationMessageReq;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.ChatConversationMessageMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ChatConversationMessageService {

    @Resource
    private ChatConversationMessageMapper chatConversationMessageMapper;

    /**
     * 分页查询会话消息
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 消息分页结果
     */
    public PageInfo<ChatConversationMessage> queryList(ChatConversationMessageReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空");
        }
        Condition<ChatConversationMessage> condition = new Condition<>(ChatConversationMessage.class);
        if (req.getSessionId() != null) {
            condition.and().andEqual(ChatConversationMessage::getSessionId, req.getSessionId());
        }
        if (StringUtils.isNotEmpty(req.getContent())) {
            condition.and().andLike(ChatConversationMessage::getContent, "%" + req.getContent() + "%");
        }
        if (StringUtils.isNotEmpty(req.getRole())) {
            condition.and().andEqual(ChatConversationMessage::getRole, req.getRole());
        }
        if (StringUtils.isNotEmpty(req.getChatType())) {
            condition.and().andEqual(ChatConversationMessage::getChatType, req.getChatType());
        }
        if (StringUtils.isNotEmpty(req.getCreatedBy())) {
            condition.and().andEqual(ChatConversationMessage::getCreatedBy, req.getCreatedBy());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(ChatConversationMessage::getUpdatedBy, req.getUpdatedBy());
        }
        if (StringUtils.isNotEmpty(req.getMessageKey())) {
            condition.and().andEqual(ChatConversationMessage::getMessageKey, req.getMessageKey());
        }
        Hints<ChatConversationMessage> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ChatConversationMessage> list = chatConversationMessageMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增会话消息
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(ChatConversationMessage req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatConversationMessageMapper.save(req);
        return req.getId();
    }

    /**
     * 更新会话消息
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, ChatConversationMessage req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatConversationMessageMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询会话消息
     * @param id 主键ID
     * @return 会话消息实体
     */
    public ChatConversationMessage getByAssistantMessageKey(String messageKey) {
        if (StringUtils.isEmpty(messageKey)) {
            throw new HTestConfigException("消息Key不能为空");
        }
        Condition<ChatConversationMessage> condition = new Condition<>(ChatConversationMessage.class);
        condition.and().andEqual(ChatConversationMessage::getMessageKey, messageKey);
        condition.and().andEqual(ChatConversationMessage::getRole, "assistant");
        return chatConversationMessageMapper.findOne(condition);
    }

    /**
     * 根据ID删除会话消息
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        chatConversationMessageMapper.deleteByPrimaryKey(id);
    }
}


