package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseRule;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseRuleMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgeBaseRuleService {

    @Resource
    private KnowledgeBaseRuleMapper knowledgeBaseRuleMapper;

    /**
     * 分页查询规则
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 规则分页结果
     */
    public PageInfo<KnowledgeBaseRule> queryList(KnowledgeBaseRule req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseRule> condition = new Condition<>(KnowledgeBaseRule.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getRuleType())) {
                condition.and().andEqual(KnowledgeBaseRule::getRuleType, req.getRuleType());
            }
            if (req.getFeatureVersionId() != null) {
                condition.and().andEqual(KnowledgeBaseRule::getFeatureVersionId, req.getFeatureVersionId());
            }
        }
        Hints<KnowledgeBaseRule> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseRule> list = knowledgeBaseRuleMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增规则
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseRule req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseRuleMapper.save(req);
        return req.getId();
    }

    /**
     * 更新规则
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseRule req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseRuleMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询规则
     * @param id 主键ID
     * @return 规则实体
     */
    public KnowledgeBaseRule getById(Long id) {
        return knowledgeBaseRuleMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除规则
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        knowledgeBaseRuleMapper.deleteByPrimaryKey(id);
    }
}


