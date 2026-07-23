package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.ChatGenerateTestcase;
import cn.caijiajia.htestconfig.mapper.ChatGenerateTestcaseMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ChatGenerateTestcaseService {

    @Resource
    private ChatGenerateTestcaseMapper chatGenerateTestcaseMapper;

    public PageInfo<ChatGenerateTestcase> queryList(ChatGenerateTestcase req, int pageNum, int pageSize) {
        Condition<ChatGenerateTestcase> condition = new Condition<>(ChatGenerateTestcase.class);
        if (req != null) {
            if (req.getMessageId() != null) {
                condition.and().andEqual(ChatGenerateTestcase::getMessageId, req.getMessageId());
            }
            if (StringUtils.isNotEmpty(req.getName())) {
                condition.and().andLike(ChatGenerateTestcase::getName, "%" + req.getName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getType())) {
                condition.and().andEqual(ChatGenerateTestcase::getType, req.getType());
            }
            if (StringUtils.isNotEmpty(req.getPriority())) {
                condition.and().andEqual(ChatGenerateTestcase::getPriority, req.getPriority());
            }
            if (StringUtils.isNotEmpty(req.getStatus())) {
                condition.and().andEqual(ChatGenerateTestcase::getStatus, req.getStatus());
            }
            if (req.getNature() != null) {
                condition.and().andEqual(ChatGenerateTestcase::getNature, req.getNature());
            }
            if (req.getPurpose() != null) {
                condition.and().andEqual(ChatGenerateTestcase::getPurpose, req.getPurpose());
            }
        }
        Hints<ChatGenerateTestcase> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<ChatGenerateTestcase> list = chatGenerateTestcaseMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    public Long save(ChatGenerateTestcase req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatGenerateTestcaseMapper.save(req);
        return req.getId();
    }

    public void update(Long id, ChatGenerateTestcase req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        chatGenerateTestcaseMapper.updateByPrimaryKey(req);
    }

    public ChatGenerateTestcase getById(Long id) {
        return chatGenerateTestcaseMapper.findByPrimaryKey(id);
    }

    public void deleteById(Long id) {
        chatGenerateTestcaseMapper.deleteByPrimaryKey(id);
    }
}


