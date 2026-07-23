package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskRequirementHighlightRiskQueryReq;
import cn.caijiajia.htestconfig.common.req.TaskRequirementHighlightRiskReq;
import cn.caijiajia.htestconfig.domain.TaskRequirementHighlightRisk;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.TaskRequirementHighlightRiskMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 需求亮点与风险服务
 */
@Service
@Slf4j
public class TaskRequirementHighlightRiskService {

    @Resource
    private TaskRequirementHighlightRiskMapper taskRequirementHighlightRiskMapper;

    /**
     * 分页查询亮点与风险
     * @param req 查询参数
     * @return 亮点与风险分页结果
     */
    public PageInfo<TaskRequirementHighlightRisk> queryList(TaskRequirementHighlightRiskQueryReq req) {
        Condition<TaskRequirementHighlightRisk> condition = new Condition<>(TaskRequirementHighlightRisk.class);
        if (req != null) {
            if (req.getAnalysisId() != null) {
                condition.and().andEqual(TaskRequirementHighlightRisk::getAnalysisId, req.getAnalysisId());
            }
            if (req.getType() != null) {
                condition.and().andEqual(TaskRequirementHighlightRisk::getType, req.getType());
            }
            if (StringUtils.isNotEmpty(req.getCategory())) {
                condition.and().andEqual(TaskRequirementHighlightRisk::getCategory, req.getCategory());
            }
            if (StringUtils.isNotEmpty(req.getSeverityLevel())) {
                condition.and().andEqual(TaskRequirementHighlightRisk::getSeverityLevel, req.getSeverityLevel());
            }
            // 过滤未删除的记录
            condition.and().andEqual(TaskRequirementHighlightRisk::getIsDel, 0);
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(TaskRequirementHighlightRisk::getIsDel, 0);
            req = new TaskRequirementHighlightRiskQueryReq();
        }
        Hints<TaskRequirementHighlightRisk> hints = new Hints<>();
        hints.addSort("created_at", Direction.ASC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskRequirementHighlightRisk> list = taskRequirementHighlightRiskMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据需求分析ID查询所有亮点与风险
     * @param analysisId 需求分析ID
     * @return 亮点与风险列表
     */
    public List<TaskRequirementHighlightRisk> listByAnalysisId(Long analysisId) {
        Condition<TaskRequirementHighlightRisk> condition = new Condition<>(TaskRequirementHighlightRisk.class);
        condition.and().andEqual(TaskRequirementHighlightRisk::getAnalysisId, analysisId);
        condition.and().andEqual(TaskRequirementHighlightRisk::getIsDel, 0);
        Hints<TaskRequirementHighlightRisk> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        return taskRequirementHighlightRiskMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据需求分析ID和类型查询
     * @param analysisId 需求分析ID
     * @param type 类型：1-需求亮点|2-需求风险
     * @return 亮点或风险列表
     */
    public List<TaskRequirementHighlightRisk> listByAnalysisIdAndType(Long analysisId, Integer type) {
        Condition<TaskRequirementHighlightRisk> condition = new Condition<>(TaskRequirementHighlightRisk.class);
        condition.and().andEqual(TaskRequirementHighlightRisk::getAnalysisId, analysisId);
        condition.and().andEqual(TaskRequirementHighlightRisk::getType, type);
        condition.and().andEqual(TaskRequirementHighlightRisk::getIsDel, 0);
        Hints<TaskRequirementHighlightRisk> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        return taskRequirementHighlightRiskMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID查询亮点与风险
     * @param id 主键ID
     * @return 亮点与风险信息
     */
    public TaskRequirementHighlightRisk getById(Long id) {
        return taskRequirementHighlightRiskMapper.findByPrimaryKey(id);
    }

    /**
     * 新增亮点与风险
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskRequirementHighlightRiskReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (StringUtils.isNotEmpty(req.getCreatedBy())) {
            req.setCreatedBy(req.getCreatedBy());
        } else {
            req.setCreatedBy(ParameterThreadLocal.getName());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            req.setUpdatedBy(req.getUpdatedBy());
        } else {
            req.setUpdatedBy(ParameterThreadLocal.getName());
        }
        req.setIsDel(0);
        if (req.getSortOrder() == null) {
            req.setSortOrder(1);
        }
        TaskRequirementHighlightRisk record = new TaskRequirementHighlightRisk();
        BeanUtils.copyProperties(req, record);
        taskRequirementHighlightRiskMapper.save(record);
        return req.getId();
    }

    /**
     * 更新亮点与风险
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(TaskRequirementHighlightRiskReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("请求ID不能为空！");
        }
        TaskRequirementHighlightRisk newRecord = new TaskRequirementHighlightRisk();
        TaskRequirementHighlightRisk dbRecord = taskRequirementHighlightRiskMapper.findByPrimaryKey(req.getId());
        BeanUtils.copyProperties(req, newRecord);
        newRecord.setCreatedBy(dbRecord.getCreatedBy());
        newRecord.setCreatedAt(dbRecord.getCreatedAt());
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            newRecord.setUpdatedBy(req.getUpdatedBy());
        } else {
            newRecord.setUpdatedBy(ParameterThreadLocal.getName());
        }
        taskRequirementHighlightRiskMapper.updateByPrimaryKey(newRecord);
    }

    /**
     * 删除亮点与风险（逻辑删除）
     * @param id 主键ID
     */
    public void deleteById(TaskRequirementHighlightRiskReq req) {
        TaskRequirementHighlightRisk risk = new TaskRequirementHighlightRisk();
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("请求ID不能为空！");
        }
        risk.setId(req.getId());
        risk.setIsDel(1);
        risk.setUpdatedAt(null);
        risk.setUpdatedBy(ParameterThreadLocal.getName());
        taskRequirementHighlightRiskMapper.updateByPrimaryKey(risk);
    }
}

