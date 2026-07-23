package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskRuleExtractQueryReq;
import cn.caijiajia.htestconfig.domain.TaskRuleExtract;
import cn.caijiajia.htestconfig.mapper.TaskRuleExtractMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 规则提取服务
 */
@Service
@Slf4j
public class TaskRuleExtractService {

    @Resource
    private TaskRuleExtractMapper taskRuleExtractMapper;

    /**
     * 分页查询规则
     * @param req 查询参数
     * @return 规则分页结果
     */
    public PageInfo<TaskRuleExtract> queryList(TaskRuleExtractQueryReq req) {
        Condition<TaskRuleExtract> condition = new Condition<>(TaskRuleExtract.class);
        if (req != null) {
            if (req.getTaskId() != null) {
                condition.and().andEqual(TaskRuleExtract::getTaskId, req.getTaskId());
            }
            if (StringUtils.isNotEmpty(req.getRuleType())) {
                condition.and().andEqual(TaskRuleExtract::getRuleType, req.getRuleType());
            }
            if (StringUtils.isNotEmpty(req.getRulePriority())) {
                condition.and().andEqual(TaskRuleExtract::getRulePriority, req.getRulePriority());
            }
            if (StringUtils.isNotEmpty(req.getModuleName())) {
                condition.and().andLike(TaskRuleExtract::getModuleName, "%" + req.getModuleName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getFunctionName())) {
                condition.and().andLike(TaskRuleExtract::getFunctionName, "%" + req.getFunctionName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getFeatureName())) {
                condition.and().andLike(TaskRuleExtract::getFeatureName, "%" + req.getFeatureName() + "%");
            }
            if (req.getStorageStatus() != null) {
                condition.and().andEqual(TaskRuleExtract::getStorageStatus, req.getStorageStatus());
            }
            // 过滤未删除的记录
            condition.and().andEqual(TaskRuleExtract::getIsDel, 0);
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(TaskRuleExtract::getIsDel, 0);
            req = new TaskRuleExtractQueryReq();
        }
        Hints<TaskRuleExtract> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        hints.addSort("created_at", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskRuleExtract> list = taskRuleExtractMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据任务ID查询所有规则
     * @param taskId 任务ID
     * @return 规则列表
     */
    public List<TaskRuleExtract> listByTaskId(Long taskId) {
        Condition<TaskRuleExtract> condition = new Condition<>(TaskRuleExtract.class);
        condition.and().andEqual(TaskRuleExtract::getTaskId, taskId);
        condition.and().andEqual(TaskRuleExtract::getIsDel, 0);
        Hints<TaskRuleExtract> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        return taskRuleExtractMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID查询规则
     * @param id 主键ID
     * @return 规则信息
     */
    public TaskRuleExtract getById(Long id) {
        return taskRuleExtractMapper.findByPrimaryKey(id);
    }

    /**
     * 新增规则
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskRuleExtract req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setIsDel(0);
        if (req.getStorageStatus() == null) {
            req.setStorageStatus(0);
        }
        if (req.getSortOrder() == null) {
            req.setSortOrder(1);
        }
        taskRuleExtractMapper.save(req);
        return req.getId();
    }

    /**
     * 更新规则
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, TaskRuleExtract req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        taskRuleExtractMapper.updateByPrimaryKey(req);
    }

    /**
     * 删除规则（逻辑删除）
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        TaskRuleExtract rule = new TaskRuleExtract();
        rule.setId(id);
        rule.setIsDel(1);
        rule.setUpdatedBy(ParameterThreadLocal.getName());
        taskRuleExtractMapper.updateByPrimaryKey(rule);
    }
}

