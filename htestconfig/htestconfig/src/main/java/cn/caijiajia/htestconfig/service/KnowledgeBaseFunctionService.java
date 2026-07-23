package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFunction;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFunctionMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class KnowledgeBaseFunctionService {

    @Resource
    private KnowledgeBaseFunctionMapper knowledgeBaseFunctionMapper;

    /**
     * 分页查询功能
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 功能分页结果
     */
    public PageInfo<KnowledgeBaseFunction> queryList(KnowledgeBaseFunction req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseFunction> condition = new Condition<>(KnowledgeBaseFunction.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getFunctionName())) {
                condition.and().andLike(KnowledgeBaseFunction::getFunctionName, "%" + req.getFunctionName() + "%");
            }
            if (req.getFunctionType() != null) {
                condition.and().andEqual(KnowledgeBaseFunction::getFunctionType, req.getFunctionType());
            }
            if (req.getFunctionStatus() != null) {
                condition.and().andEqual(KnowledgeBaseFunction::getFunctionStatus, req.getFunctionStatus());
            }
            if (req.getModuleId() != null) {
                condition.and().andEqual(KnowledgeBaseFunction::getModuleId, req.getModuleId());
            }
            if (StringUtils.isNotEmpty(req.getOwner())) {
                condition.and().andEqual(KnowledgeBaseFunction::getOwner, req.getOwner());
            }
        }
        Hints<KnowledgeBaseFunction> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseFunction> list = knowledgeBaseFunctionMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增功能
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseFunction req) {
        if (req == null) {
            throw new HTestConfigException("新增参数不能为空");
        }
        if (StringUtils.isEmpty(req.getFunctionName())) {
            throw new HTestConfigException("功能名称不能为空");
        }
        if (req.getModuleId() == null) {
            throw new HTestConfigException("所属模块ID不能为空");
        }
        if (req.getFunctionType() == null) {
            throw new HTestConfigException("功能类型不能为空");
        }
        if (StringUtils.isEmpty(req.getOwner())) {
            req.setOwner(ParameterThreadLocal.getName());
        }
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseFunctionMapper.save(req);
        return req.getId();
    }

    /**
     * 更新功能
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseFunction req) {
        if (id == null) {
            throw new HTestConfigException("功能ID不能为空");
        }
        if (req == null) {
            throw new HTestConfigException("修改参数不能为空");
        }
        if (StringUtils.isEmpty(req.getFunctionName())) {
            throw new HTestConfigException("功能名称不能为空");
        }
        if (req.getModuleId() == null) {
            throw new HTestConfigException("所属模块ID不能为空");
        }
        if (req.getFunctionType() == null) {
            throw new HTestConfigException("功能类型不能为空");
        }
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setUpdatedAt(null);
        knowledgeBaseFunctionMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询功能
     * @param id 主键ID
     * @return 功能实体
     */
    public KnowledgeBaseFunction getById(Long id) {
        if (id == null) {
            throw new HTestConfigException("功能ID不能为空");
        }
        return knowledgeBaseFunctionMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除功能
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        if (id == null) {
            throw new HTestConfigException("功能ID不能为空");
        }
        // 逻辑删除
        KnowledgeBaseFunction record = new KnowledgeBaseFunction();
        record.setId(id);
        record.setFunctionStatus(0);
        record.setUpdatedBy(ParameterThreadLocal.getName());
        record.setUpdatedAt(null);
        knowledgeBaseFunctionMapper.updateByPrimaryKey(record);
    }
}


