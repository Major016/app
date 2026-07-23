package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskRequirementAnalysisQueryReq;
import cn.caijiajia.htestconfig.common.resp.TaskRequirementAnalysisDetailResp;
import cn.caijiajia.htestconfig.common.resp.TaskRequirementHighlightRiskResp;
import cn.caijiajia.htestconfig.common.resp.TaskRequirementScoreDetailResp;
import cn.caijiajia.htestconfig.domain.TaskRequirementAnalysis;
import cn.caijiajia.htestconfig.domain.TaskRequirementHighlightRisk;
import cn.caijiajia.htestconfig.domain.TaskRequirementScoreDetail;
import cn.caijiajia.htestconfig.mapper.TaskRequirementAnalysisMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 需求分析服务
 */
@Service
@Slf4j
public class TaskRequirementAnalysisService {

    @Resource
    private TaskRequirementAnalysisMapper taskRequirementAnalysisMapper;

    @Resource
    private TaskRequirementScoreDetailService taskRequirementScoreDetailService;

    @Resource
    private TaskRequirementHighlightRiskService taskRequirementHighlightRiskService;

    /**
     * 分页查询需求分析
     * @param req 查询参数
     * @return 需求分析分页结果
     */
    public PageInfo<TaskRequirementAnalysis> queryList(TaskRequirementAnalysisQueryReq req) {
        Condition<TaskRequirementAnalysis> condition = new Condition<>(TaskRequirementAnalysis.class);
        if (req != null) {
            if (req.getTaskId() != null) {
                condition.and().andEqual(TaskRequirementAnalysis::getTaskId, req.getTaskId());
            }
            if (StringUtils.isNotEmpty(req.getQualityRating())) {
                condition.and().andEqual(TaskRequirementAnalysis::getQualityRating, req.getQualityRating());
            }
            // 过滤未删除的记录
            condition.and().andEqual(TaskRequirementAnalysis::getIsDel, 0);
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(TaskRequirementAnalysis::getIsDel, 0);
            req = new TaskRequirementAnalysisQueryReq();
        }
        Hints<TaskRequirementAnalysis> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskRequirementAnalysis> list = taskRequirementAnalysisMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据ID查询需求分析
     * @param id 主键ID
     * @return 需求分析信息
     */
    public TaskRequirementAnalysis getById(Long id) {
        return taskRequirementAnalysisMapper.findByPrimaryKey(id);
    }

    /**
     * 根据任务ID查询需求分析
     * @param taskId 任务ID
     * @return 需求分析信息
     */
    public TaskRequirementAnalysis getByTaskId(Long taskId) {
        Condition<TaskRequirementAnalysis> condition = new Condition<>(TaskRequirementAnalysis.class);
        condition.and().andEqual(TaskRequirementAnalysis::getTaskId, taskId);
        condition.and().andEqual(TaskRequirementAnalysis::getIsDel, 0);
        List<TaskRequirementAnalysis> list = taskRequirementAnalysisMapper.findAllByCondition(condition);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 新增需求分析
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskRequirementAnalysis req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        req.setIsDel(0);
        taskRequirementAnalysisMapper.save(req);
        return req.getId();
    }

    /**
     * 更新需求分析
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, TaskRequirementAnalysis req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        taskRequirementAnalysisMapper.updateByPrimaryKey(req);
    }

    /**
     * 删除需求分析（逻辑删除）
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        TaskRequirementAnalysis analysis = new TaskRequirementAnalysis();
        analysis.setId(id);
        analysis.setIsDel(1);
        analysis.setUpdatedBy(ParameterThreadLocal.getName());
        taskRequirementAnalysisMapper.updateByPrimaryKey(analysis);
    }

    /**
     * 根据任务ID获取需求分析详情（包含评分详情和亮点风险信息）
     * 
     * @param taskId 任务ID，关联task_management表
     * @return 需求分析详情响应对象，包含：
     *         - 需求分析基本信息（概述、综合评分、质量评级、核心建议等）
     *         - 评分详情列表（各维度评分及评分原因）
     *         - 亮点和风险点列表（需求亮点和风险信息）
     *         如果任务ID对应的需求分析不存在，返回null
     */
    public TaskRequirementAnalysisDetailResp getTaskRequirementAnalysisDetail(Long taskId) {
        // 参数校验
        if (taskId == null) {
            log.warn("查询需求分析详情时，任务ID为空");
            return null;
        }

        // 1. 根据任务ID查询需求分析基本信息
        TaskRequirementAnalysis analysis = getByTaskId(taskId);
        if (analysis == null) {
            log.info("任务ID[{}]对应的需求分析不存在", taskId);
            return null;
        }

        // 2. 构建响应对象并复制基本信息
        TaskRequirementAnalysisDetailResp resp = new TaskRequirementAnalysisDetailResp();
        BeanUtils.copyProperties(analysis, resp);

        // 3. 查询并设置评分详情列表
        List<TaskRequirementScoreDetail> scoreDetailList = taskRequirementScoreDetailService.listByAnalysisId(analysis.getId());
        if (CollectionUtils.isNotEmpty(scoreDetailList)) {
            List<TaskRequirementScoreDetailResp> scoreDetailRespList = scoreDetailList.stream()
                    .map(this::convertScoreDetailToResp)
                    .collect(Collectors.toList());
            resp.setScoreDetailList(scoreDetailRespList);
        } else {
            resp.setScoreDetailList(new ArrayList<>());
        }

        // 4. 查询并设置亮点和风险点列表
        List<TaskRequirementHighlightRisk> highlightRiskList = taskRequirementHighlightRiskService.listByAnalysisId(analysis.getId());
        if (CollectionUtils.isNotEmpty(highlightRiskList)) {
            // 4.1 过滤并转换需求亮点列表（type=1且未删除），按category排序
            List<TaskRequirementHighlightRiskResp> highlightRespList = highlightRiskList.stream()
                    .filter(item -> item.getType() == 1 && item.getIsDel() == 0)
                    .map(this::convertHighlightRiskToResp)
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(
                            TaskRequirementHighlightRiskResp::getCategory,
                            Comparator.nullsLast(String::compareTo)))
                    .collect(Collectors.toList());
            
            // 4.2 过滤并转换需求风险列表（type=2且未删除），先按category排序，然后按subCategory排序
            List<TaskRequirementHighlightRiskResp> riskRespList = highlightRiskList.stream()
                    .filter(item -> item.getType() == 2 && item.getIsDel() == 0)
                    .map(this::convertHighlightRiskToResp)
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(
                            TaskRequirementHighlightRiskResp::getCategory,
                            Comparator.nullsLast(String::compareTo))
                            .thenComparing(
                                    TaskRequirementHighlightRiskResp::getSubCategory,
                                    Comparator.nullsLast(String::compareTo)))
                    .collect(Collectors.toList());

            resp.setHighlightList(highlightRespList);
            resp.setRiskList(riskRespList);
        } else {
            resp.setHighlightList(new ArrayList<>());
            resp.setRiskList(new ArrayList<>());
        }
        return resp;
    }

    /**
     * 将评分详情实体转换为响应对象
     * 
     * @param scoreDetail 评分详情实体
     * @return 评分详情响应对象
     */
    private TaskRequirementScoreDetailResp convertScoreDetailToResp(TaskRequirementScoreDetail scoreDetail) {
        if (scoreDetail == null) {
            return null;
        }
        TaskRequirementScoreDetailResp resp = new TaskRequirementScoreDetailResp();
        BeanUtils.copyProperties(scoreDetail, resp);
        return resp;
    }

    /**
     * 将亮点风险实体转换为响应对象
     * 
     * @param highlightRisk 亮点风险实体
     * @return 亮点风险响应对象
     */
    private TaskRequirementHighlightRiskResp convertHighlightRiskToResp(TaskRequirementHighlightRisk highlightRisk) {
        if (highlightRisk == null) {
            return null;
        }
        TaskRequirementHighlightRiskResp resp = new TaskRequirementHighlightRiskResp();
        BeanUtils.copyProperties(highlightRisk, resp);
        return resp;
    }
}

