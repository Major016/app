package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseAttachment;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseAttachmentMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 知识库附件领域服务
 */
@Service
public class KnowledgeBaseAttachmentService {

    @Resource
    private KnowledgeBaseAttachmentMapper knowledgeBaseAttachmentMapper;

    /**
     * 分页查询附件列表
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 附件分页结果
     */
    public PageInfo<KnowledgeBaseAttachment> queryList(KnowledgeBaseAttachment req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseAttachment> condition = new Condition<>(KnowledgeBaseAttachment.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getAttachmentType())) {
                condition.and().andEqual(KnowledgeBaseAttachment::getAttachmentType, req.getAttachmentType());
            }
            if (StringUtils.isNotEmpty(req.getAttachmentName())) {
                condition.and().andLike(KnowledgeBaseAttachment::getAttachmentName, "%" + req.getAttachmentName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getParentType())) {
                condition.and().andEqual(KnowledgeBaseAttachment::getParentType, req.getParentType());
            }
            if (req.getParentId() != null) {
                condition.and().andEqual(KnowledgeBaseAttachment::getParentId, req.getParentId());
            }
        }
        Hints<KnowledgeBaseAttachment> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseAttachment> list = knowledgeBaseAttachmentMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增附件
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseAttachment req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseAttachmentMapper.save(req);
        return req.getId();
    }

    /**
     * 更新附件
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseAttachment req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseAttachmentMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询附件
     * @param id 主键ID
     * @return 附件实体
     */
    public KnowledgeBaseAttachment getById(Long id) {
        return knowledgeBaseAttachmentMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除附件
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        knowledgeBaseAttachmentMapper.deleteByPrimaryKey(id);
    }
}


