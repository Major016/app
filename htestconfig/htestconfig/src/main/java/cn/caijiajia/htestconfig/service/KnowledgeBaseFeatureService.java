package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeature;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFeatureMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgeBaseFeatureService {

    @Resource
    private KnowledgeBaseFeatureMapper knowledgeBaseFeatureMapper;

    /**
     * 分页查询特性
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 特性分页结果
     */
    public PageInfo<KnowledgeBaseFeature> queryList(KnowledgeBaseFeature req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseFeature> condition = new Condition<>(KnowledgeBaseFeature.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getFeatureName())) {
                condition.and().andLike(KnowledgeBaseFeature::getFeatureName, "%" + req.getFeatureName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getFeaturePriority())) {
                condition.and().andEqual(KnowledgeBaseFeature::getFeaturePriority, req.getFeaturePriority());
            }
            if (req.getFunctionId() != null) {
                condition.and().andEqual(KnowledgeBaseFeature::getFunctionId, req.getFunctionId());
            }
            if (StringUtils.isNotEmpty(req.getOwner())) {
                condition.and().andEqual(KnowledgeBaseFeature::getOwner, req.getOwner());
            }
        }
        Hints<KnowledgeBaseFeature> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseFeature> list = knowledgeBaseFeatureMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增特性
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseFeature req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (StringUtils.isEmpty(req.getFeatureName())) {
            throw new HTestConfigException("功能点名称不能为空！");
        }
        if (req.getFunctionId() == null) {
            throw new HTestConfigException("所属功能ID不能为空！");
        }
        // featurePriority 有默认值，如果为空则设置默认值
        if (StringUtils.isEmpty(req.getFeaturePriority())) {
            req.setFeaturePriority("P1");
        }
        if (StringUtils.isEmpty(req.getOwner())) {
            req.setOwner(ParameterThreadLocal.getName());
        }
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseFeatureMapper.save(req);
        return req.getId();
    }

    /**
     * 更新特性
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseFeature req) {
        if (id == null) {
            throw new HTestConfigException("功能点ID不能为空");
        }
        if (req == null) {
            throw new HTestConfigException("修改参数不能为空");
        }
        if (StringUtils.isEmpty(req.getFeatureName())) {
            throw new HTestConfigException("功能点名称不能为空");
        }
        if (req.getFunctionId() == null) {
            throw new HTestConfigException("所属功能ID不能为空");
        }
        // featurePriority 有默认值，如果为空则设置默认值
        if (StringUtils.isEmpty(req.getFeaturePriority())) {
            req.setFeaturePriority("P1");
        }
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setUpdatedAt(null);
        knowledgeBaseFeatureMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询特性
     * @param id 主键ID
     * @return 特性实体
     */
    public KnowledgeBaseFeature getById(Long id) {
        if (id == null) {
            throw new HTestConfigException("功能点ID不能为空");
        }
        return knowledgeBaseFeatureMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除特性
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        if (id == null) {
            throw new HTestConfigException("功能点ID不能为空");
        }
        knowledgeBaseFeatureMapper.deleteByPrimaryKey(id);
    }
}


