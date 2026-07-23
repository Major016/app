package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.domain.TaskRequirementScoreDetail;
import cn.caijiajia.htestconfig.mapper.TaskRequirementScoreDetailMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 需求分析评分依据服务
 */
@Service
@Slf4j
public class TaskRequirementScoreDetailService {

    @Resource
    private TaskRequirementScoreDetailMapper taskRequirementScoreDetailMapper;

    /**
     * 分页查询评分依据
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 评分依据分页结果
     */
    public PageInfo<TaskRequirementScoreDetail> queryList(TaskRequirementScoreDetail req, int pageNum, int pageSize) {
        Condition<TaskRequirementScoreDetail> condition = new Condition<>(TaskRequirementScoreDetail.class);
        if (req != null) {
            if (req.getAnalysisId() != null) {
                condition.and().andEqual(TaskRequirementScoreDetail::getAnalysisId, req.getAnalysisId());
            }
            if (StringUtils.isNotEmpty(req.getDimension())) {
                condition.and().andEqual(TaskRequirementScoreDetail::getDimension, req.getDimension());
            }
        }
        Hints<TaskRequirementScoreDetail> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<TaskRequirementScoreDetail> list = taskRequirementScoreDetailMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据需求分析ID查询所有评分依据
     * @param analysisId 需求分析ID
     * @return 评分依据列表
     */
    public List<TaskRequirementScoreDetail> listByAnalysisId(Long analysisId) {
        Condition<TaskRequirementScoreDetail> condition = new Condition<>(TaskRequirementScoreDetail.class);
        condition.and().andEqual(TaskRequirementScoreDetail::getAnalysisId, analysisId);
        Hints<TaskRequirementScoreDetail> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        return taskRequirementScoreDetailMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID查询评分依据
     * @param id 主键ID
     * @return 评分依据信息
     */
    public TaskRequirementScoreDetail getById(Long id) {
        return taskRequirementScoreDetailMapper.findByPrimaryKey(id);
    }

    /**
     * 新增评分依据
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskRequirementScoreDetail req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        if (req.getSortOrder() == null) {
            req.setSortOrder(1);
        }
        taskRequirementScoreDetailMapper.save(req);
        return req.getId();
    }

    /**
     * 更新评分依据
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, TaskRequirementScoreDetail req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        taskRequirementScoreDetailMapper.updateByPrimaryKey(req);
    }

    /**
     * 删除评分依据
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        taskRequirementScoreDetailMapper.deleteByPrimaryKey(id);
    }
}

