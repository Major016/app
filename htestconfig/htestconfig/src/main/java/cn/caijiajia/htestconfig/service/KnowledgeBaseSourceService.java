package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseSource;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseSourceMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgeBaseSourceService {

    @Resource
    private KnowledgeBaseSourceMapper knowledgeBaseSourceMapper;

    /**
     * 分页查询来源
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 来源分页结果
     */
    public PageInfo<KnowledgeBaseSource> queryList(KnowledgeBaseSource req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseSource> condition = new Condition<>(KnowledgeBaseSource.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getSourceType())) {
                condition.and().andEqual(KnowledgeBaseSource::getSourceType, req.getSourceType());
            }
            if (StringUtils.isNotEmpty(req.getSourceName())) {
                condition.and().andLike(KnowledgeBaseSource::getSourceName, "%" + req.getSourceName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getParentType())) {
                condition.and().andEqual(KnowledgeBaseSource::getParentType, req.getParentType());
            }
            if (req.getParentId() != null) {
                condition.and().andEqual(KnowledgeBaseSource::getParentId, req.getParentId());
            }
        }
        Hints<KnowledgeBaseSource> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseSource> list = knowledgeBaseSourceMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增来源
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseSource req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseSourceMapper.save(req);
        return req.getId();
    }

    /**
     * 更新来源
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseSource req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseSourceMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询来源
     * @param id 主键ID
     * @return 来源实体
     */
    public KnowledgeBaseSource getById(Long id) {
        return knowledgeBaseSourceMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除来源
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        knowledgeBaseSourceMapper.deleteByPrimaryKey(id);
    }
}


