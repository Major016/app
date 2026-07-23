package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.enums.RulePriorityEnum;
import cn.caijiajia.htestconfig.domain.ChatConversationMessage;
import cn.caijiajia.htestconfig.domain.ChatGenerateRule;
import cn.caijiajia.htestconfig.dto.chat.req.ChatGenerateRuleListReq;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.ChatConversationMessageMapper;
import cn.caijiajia.htestconfig.mapper.ChatGenerateRuleMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.C;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ChatGenerateRuleService {

    @Resource
    private ChatGenerateRuleMapper chatGenerateRuleMapper;

    @Resource
    private ChatConversationMessageMapper chatConversationMessageMapper;

    @Resource
    private ChatConversationMessageService chatConversationMessageService;


    public PageInfo<ChatGenerateRule> queryList(ChatGenerateRuleListReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        Condition<ChatGenerateRule> condition = new Condition<>(ChatGenerateRule.class);
        if (req.getMessageId() != null) {
            condition.and().andEqual(ChatGenerateRule::getMessageId, req.getMessageId());
        }
        if (req.getRuleType() != null) {
            condition.and().andIn(ChatGenerateRule::getRuleType, req.getRuleType());
        }
        if (req.getRuleAccept() != null) {
            condition.and().andIn(ChatGenerateRule::getRuleAccept, req.getRuleAccept());
        }
        if (StringUtils.isNotEmpty(req.getProduct())) {
            condition.and().andLike(ChatGenerateRule::getProduct, "%" + req.getProduct() + "%");
        }
        if (StringUtils.isNotEmpty(req.getModuleName())) {
            condition.and().andLike(ChatGenerateRule::getModuleName, "%" + req.getModuleName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getFunctionName())) {
            condition.and().andLike(ChatGenerateRule::getFunctionName, "%" + req.getFunctionName() + "%");
        }
        if (req.getRulePriority() != null) {
            condition.and().andIn(ChatGenerateRule::getRulePriority, req.getRulePriority());
        }
        if (StringUtils.isNotEmpty(req.getRuleDesc())) {
            condition.and().andLike(ChatGenerateRule::getRuleDesc, "%" + req.getRuleDesc() + "%");
        }
        if (StringUtils.isNotEmpty(req.getCreatedBy())) {
            condition.and().andEqual(ChatGenerateRule::getCreatedBy, req.getCreatedBy());
        }
        if (StringUtils.isNotEmpty(req.getMessageKey())) {
            ChatConversationMessage chatConversationMessage = chatConversationMessageService.getByAssistantMessageKey(req.getMessageKey());
            if (chatConversationMessage != null) {
                condition.and().andEqual(ChatGenerateRule::getMessageId, chatConversationMessage.getId());
            }
        }
        Hints<ChatGenerateRule> hints = new Hints<>();
        hints.addSort(req.getSortBy(), Direction.valueOf(req.getDirect()));
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ChatGenerateRule> list = chatGenerateRuleMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    public Long save(ChatGenerateRule req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatGenerateRuleMapper.save(req);
        return req.getId();
    }

    public void update(Long id, ChatGenerateRule req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatGenerateRuleMapper.updateByPrimaryKey(req);
    }

    public ChatGenerateRule getById(Long id) {
        return chatGenerateRuleMapper.findByPrimaryKey(id);
    }

    public void deleteById(Long id) {
        if (id == null) {
            throw new HTestConfigException("id不能为空");
        }
        chatGenerateRuleMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据消息ID查询规则列表
     */
    public List<ChatGenerateRule> getByMessageId(Long messageId) {
        Condition<ChatGenerateRule> condition = new Condition<>(ChatGenerateRule.class);
        condition.and().andEqual(ChatGenerateRule::getMessageId, messageId);
        return chatGenerateRuleMapper.findAllByCondition(condition);
    }

    public void accept(Long id) {
        if (id == null) {
            throw new HTestConfigException("id不能为空");
        }
        ChatGenerateRule chatGenerateRule = chatGenerateRuleMapper.findByPrimaryKey(id);
        if (chatGenerateRule.getRuleAccept() == null || chatGenerateRule.getRuleAccept() == 0) {
            chatGenerateRule.setRuleAccept(1);
        } else {
            chatGenerateRule.setRuleAccept(0);
        }
        chatGenerateRule.setUpdatedBy(ParameterThreadLocal.getName());
        chatGenerateRule.setUpdatedAt(null);
        chatGenerateRuleMapper.updateByPrimaryKey(chatGenerateRule);
    }

    public void extractRulesToJson(List<String> chatTypes, String role) {
        if (CollectionUtils.isEmpty(chatTypes)) {
            return;
        }
        Condition<ChatConversationMessage> condition =  new Condition<>(ChatConversationMessage.class);
        condition.and().andIn(ChatConversationMessage::getChatType, chatTypes);
        condition.and().andEqual(ChatConversationMessage::getRole, StringUtils.isNotEmpty(role) ? role : "assistant");
        condition.and().andEqual(ChatConversationMessage::getStatus, 0);
        List<ChatConversationMessage> messages = chatConversationMessageMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(messages)) {
            return;
        }

        messages.forEach(message -> {
            try {
                List<ChatGenerateRule> rules = extractAndSaveRulesToJson(message);

                if (CollectionUtils.isNotEmpty(rules)) {
                    rules.forEach(rule -> {
                        chatGenerateRuleMapper.save(rule);
                    });
                }
            } catch (Exception e) {
                log.error("解析规则失败，messageId:{}", message.getId(), e);
            }
            message.setStatus(1);
            message.setUpdatedAt(null);
            chatConversationMessageMapper.updateByPrimaryKey(message);
        });
    }

    /**
     * 通用方法：从 Markdown 表格中提取规则并转为 JSON
     * @param message ChatConversationMessage 对象
     * @return JSON 字符串
     */
    public static List<ChatGenerateRule> extractAndSaveRulesToJson(ChatConversationMessage message) throws Exception {
        if (message == null || StringUtils.isEmpty(message.getContent())) {
            return Collections.emptyList();
        }

        // 匹配所有表格行（以|开头和结尾）
        String rowRegex = "^\\|.*\\|$";
        Pattern pattern = Pattern.compile(rowRegex, Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(message.getContent());

        List<ChatGenerateRule> rules = new ArrayList<>();

        while (matcher.find()) {
            String row = matcher.group();

            // 跳过表头和分隔符行
            if (row.contains("序号") || row.matches("^\\|[-\\s:|]+\\|$")) {
                continue;
            }

            // 去掉首尾的 | 再 split
            String[] cols = row.substring(1, row.length() - 1).split("\\|");

            // 列数不足则跳过
            if (cols.length < 5) {
                continue;
            }

            String indexNum = cols[0].trim();
            String featureName = cols[1].trim();
            String ruleDesc = cols[2].trim();
            String ruleType = cols[3].trim();
            String rulePriority = cols[4].trim();

            ChatGenerateRule chatGenerateRule = new ChatGenerateRule();
            chatGenerateRule.setIndexNum(indexNum);
            chatGenerateRule.setFeatureName(featureName);
            // 去掉 markdown 粗体 **
            ruleDesc = ruleDesc.replace("**", "").trim();
            chatGenerateRule.setRuleDesc(ruleDesc);
            chatGenerateRule.setRuleType(ruleType);
            chatGenerateRule.setRulePriority(RulePriorityEnum.getPriorityByDescription(rulePriority));
            chatGenerateRule.setCreatedBy(message.getCreatedBy());
            chatGenerateRule.setUpdatedBy(message.getCreatedBy());
            chatGenerateRule.setMessageId(message.getId());

            rules.add(chatGenerateRule);
        }
        return rules;
    }

    public void generateRules(String messageKey) throws Exception {
        if (StringUtils.isEmpty(messageKey)) {
            throw new HTestConfigException("messageKey不能为空");
        }
        ChatConversationMessage chatConversationMessage = chatConversationMessageService.getByAssistantMessageKey(messageKey);
        if (Objects.isNull(chatConversationMessage)) {
            return;
        }

        Condition<ChatGenerateRule> condition = new Condition<>(ChatGenerateRule.class);
        condition.and().andEqual(ChatGenerateRule::getMessageId, chatConversationMessage.getId());
        List<ChatGenerateRule> dbChatGenerateRules = chatGenerateRuleMapper.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(dbChatGenerateRules)) {
            return;
        }

        List<ChatGenerateRule> rules = extractAndSaveRulesToJson(chatConversationMessage);

        if (CollectionUtils.isNotEmpty(rules)) {
            rules.forEach(rule -> {
                chatGenerateRuleMapper.save(rule);
            });
        }
    }
}
