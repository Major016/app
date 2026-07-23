package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeatureVersion;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFeatureVersionMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgeBaseFeatureVersionService {

    @Resource
    private KnowledgeBaseFeatureVersionMapper knowledgeBaseFeatureVersionMapper;

    /**
     * 分页查询特性版本
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 特性版本分页结果
     */
    public PageInfo<KnowledgeBaseFeatureVersion> queryList(KnowledgeBaseFeatureVersion req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseFeatureVersion> condition = new Condition<>(KnowledgeBaseFeatureVersion.class);
        if (req != null) {
            if (req.getFeatureId() != null) {
                condition.and().andEqual(KnowledgeBaseFeatureVersion::getFeatureId, req.getFeatureId());
            }
            if (StringUtils.isNotEmpty(req.getVersionNumber())) {
                condition.and().andEqual(KnowledgeBaseFeatureVersion::getVersionNumber, req.getVersionNumber());
            }
            if (req.getVersionStatus() != null) {
                condition.and().andEqual(KnowledgeBaseFeatureVersion::getVersionStatus, req.getVersionStatus());
            }
        }
        Hints<KnowledgeBaseFeatureVersion> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseFeatureVersion> list = knowledgeBaseFeatureVersionMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增特性版本
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseFeatureVersion req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (req.getFeatureId() == null) {
            throw new HTestConfigException("featureId不能为空");
        }
        if (StringUtils.isEmpty(req.getVersionNumber())) {
            throw new HTestConfigException("版本号不能为空！");
        }
        req.setFeatureId(req.getFeatureId());
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseFeatureVersionMapper.save(req);
        return req.getId();
    }

    /**
     * 更新特性版本
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseFeatureVersion req) {
        if (id == null) {
            throw new HTestConfigException("版本ID不能为空");
        }
        if (req == null) {
            throw new HTestConfigException("修改参数不能为空");
        }
        if (StringUtils.isEmpty(req.getVersionNumber())) {
            throw new HTestConfigException("版本号不能为空");
        }
        if (req.getFeatureId() == null) {
            throw new HTestConfigException("featureId不能为空");
        }
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setUpdatedAt(null);
        knowledgeBaseFeatureVersionMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询特性版本
     * @param id 主键ID
     * @return 特性版本实体
     */
    public KnowledgeBaseFeatureVersion getById(Long featureId, Long id) {
        if (featureId == null) {
            throw new HTestConfigException("featureId不能为空");
        }
        if (id == null) {
            throw new HTestConfigException("id不能为空");
        }
        Condition<KnowledgeBaseFeatureVersion> condition = new Condition<>(KnowledgeBaseFeatureVersion.class);
        condition.and().andEqual(KnowledgeBaseFeatureVersion::getFeatureId, featureId);
        condition.and().andEqual(KnowledgeBaseFeatureVersion::getId, id);
        return knowledgeBaseFeatureVersionMapper.findOne(condition);
    }

    /**
     * 根据ID删除特性版本
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        knowledgeBaseFeatureVersionMapper.deleteByPrimaryKey(id);
    }

    public List<KnowledgeBaseFeatureVersion>  listByFunctionId(Long id) {
        if (id == null) {
            throw new HTestConfigException("id不能为空");
        }
        Condition<KnowledgeBaseFeatureVersion> condition = new Condition<>(KnowledgeBaseFeatureVersion.class);
        condition.and().andEqual(KnowledgeBaseFeatureVersion::getFeatureId, id);
        Hints<KnowledgeBaseFeatureVersion> hints = new Hints<>();
        hints.addSort("created_at", Direction.DESC);
        return knowledgeBaseFeatureVersionMapper.findAllByConditionHints(condition, hints);
    }
}


