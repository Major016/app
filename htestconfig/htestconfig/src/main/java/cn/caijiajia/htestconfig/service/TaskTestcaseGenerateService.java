package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskTestcaseGenerateQueryReq;
import cn.caijiajia.htestconfig.domain.TaskTestcaseGenerate;
import cn.caijiajia.htestconfig.mapper.TaskTestcaseGenerateMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用例生成服务
 */
@Service
@Slf4j
public class TaskTestcaseGenerateService {

    @Resource
    private TaskTestcaseGenerateMapper taskTestcaseGenerateMapper;

    /**
     * 分页查询用例
     * @param req 查询参数
     * @return 用例分页结果
     */
    public PageInfo<TaskTestcaseGenerate> queryList(TaskTestcaseGenerateQueryReq req) {
        Condition<TaskTestcaseGenerate> condition = new Condition<>(TaskTestcaseGenerate.class);
        if (req != null) {
            if (req.getTaskId() != null) {
                condition.and().andEqual(TaskTestcaseGenerate::getTaskId, req.getTaskId());
            }
            if (StringUtils.isNotEmpty(req.getCaseName())) {
                condition.and().andLike(TaskTestcaseGenerate::getCaseName, "%" + req.getCaseName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getModuleName())) {
                condition.and().andLike(TaskTestcaseGenerate::getModuleName, "%" + req.getModuleName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getFunctionName())) {
                condition.and().andLike(TaskTestcaseGenerate::getFunctionName, "%" + req.getFunctionName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getFeatureName())) {
                condition.and().andLike(TaskTestcaseGenerate::getFeatureName, "%" + req.getFeatureName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getType())) {
                condition.and().andEqual(TaskTestcaseGenerate::getType, req.getType());
            }
            if (req.getPurpose() != null) {
                condition.and().andEqual(TaskTestcaseGenerate::getPurpose, req.getPurpose());
            }
            if (req.getNature() != null) {
                condition.and().andEqual(TaskTestcaseGenerate::getNature, req.getNature());
            }
            if (StringUtils.isNotEmpty(req.getPriority())) {
                condition.and().andEqual(TaskTestcaseGenerate::getPriority, req.getPriority());
            }
            if (req.getStorageStatus() != null) {
                condition.and().andEqual(TaskTestcaseGenerate::getStorageStatus, req.getStorageStatus());
            }
            // 过滤未删除的记录
            condition.and().andEqual(TaskTestcaseGenerate::getIsDel, 0);
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(TaskTestcaseGenerate::getIsDel, 0);
            req = new TaskTestcaseGenerateQueryReq();
        }
        Hints<TaskTestcaseGenerate> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskTestcaseGenerate> list = taskTestcaseGenerateMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据任务ID查询所有用例
     * @param taskId 任务ID
     * @return 用例列表
     */
    public List<TaskTestcaseGenerate> listByTaskId(Long taskId) {
        Condition<TaskTestcaseGenerate> condition = new Condition<>(TaskTestcaseGenerate.class);
        condition.and().andEqual(TaskTestcaseGenerate::getTaskId, taskId);
        condition.and().andEqual(TaskTestcaseGenerate::getIsDel, 0);
        Hints<TaskTestcaseGenerate> hints = new Hints<>();
        hints.addSort("sort_order", Direction.ASC);
        return taskTestcaseGenerateMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID查询用例
     * @param id 主键ID
     * @return 用例信息
     */
    public TaskTestcaseGenerate getById(Long id) {
        return taskTestcaseGenerateMapper.findByPrimaryKey(id);
    }

    /**
     * 新增用例
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskTestcaseGenerate req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setIsDel(0);
        if (req.getStorageStatus() == null) {
            req.setStorageStatus(0);
        }
        if (req.getSortOrder() == null) {
            req.setSortOrder(1);
        }
        if (req.getPurpose() == null) {
            req.setPurpose(1);
        }
        if (req.getNature() == null) {
            req.setNature(1);
        }
        taskTestcaseGenerateMapper.save(req);
        return req.getId();
    }

    /**
     * 更新用例
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, TaskTestcaseGenerate req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        taskTestcaseGenerateMapper.updateByPrimaryKey(req);
    }

    /**
     * 删除用例（逻辑删除）
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        TaskTestcaseGenerate testcase = new TaskTestcaseGenerate();
        testcase.setId(id);
        testcase.setIsDel(1);
        testcase.setUpdatedBy(ParameterThreadLocal.getName());
        taskTestcaseGenerateMapper.updateByPrimaryKey(testcase);
    }
}

