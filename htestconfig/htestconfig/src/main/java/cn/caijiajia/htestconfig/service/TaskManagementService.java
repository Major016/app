package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskManagementAddReq;
import cn.caijiajia.htestconfig.common.req.TaskManagementQueryReq;
import cn.caijiajia.htestconfig.common.resp.TaskExecuteResp;
import cn.caijiajia.htestconfig.common.vo.BatchTaskConfigVo;
import cn.caijiajia.htestconfig.comp.HTestAiComp;
import cn.caijiajia.htestconfig.domain.CommonConfig;
import cn.caijiajia.htestconfig.domain.TaskManagement;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.TaskManagementMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务管理服务
 */
@Service
@Slf4j
public class TaskManagementService {

    @Resource
    private TaskManagementMapper taskManagementMapper;

    @Resource
    private JiraIssuesService jiraIssuesService;

    @Resource
    private CommonConfigService commonConfigService;

    @Resource
    private HTestAiComp hTestAiComp;

    /**
     * 分页查询任务
     * @param req 查询参数
     * @return 任务分页结果
     */
    public PageInfo<TaskManagement> queryList(TaskManagementQueryReq req) {
        Condition<TaskManagement> condition = new Condition<>(TaskManagement.class);
        if (req != null) {
            // 任务标题 - 模糊查询
            if (StringUtils.isNotEmpty(req.getTitle())) {
                condition.and().andLike(TaskManagement::getTitle, "%" + req.getTitle() + "%");
            }
            // 任务类型 - IN查询
            if (CollectionUtils.isNotEmpty(req.getTaskTypeList())) {
                condition.and().andIn(TaskManagement::getTaskType, req.getTaskTypeList());
            }
            // 文本分析方式 - IN查询
            if (CollectionUtils.isNotEmpty(req.getAnalysisTypeList())) {
                condition.and().andIn(TaskManagement::getAnalysisType, req.getAnalysisTypeList());
            }
            // 处理方式 - IN查询
            if (CollectionUtils.isNotEmpty(req.getProcessModeList())) {
                condition.and().andIn(TaskManagement::getProcessMode, req.getProcessModeList());
            }
            // 是否使用缓存 - 精确查询
            if (req.getIsCache() != null) {
                condition.and().andEqual(TaskManagement::getIsCache, req.getIsCache());
            }
            // 处理状态 - IN查询
            if (CollectionUtils.isNotEmpty(req.getProcessStatusList())) {
                condition.and().andIn(TaskManagement::getProcessStatus, req.getProcessStatusList());
            }
            // 产品名称 - 模糊查询
            if (StringUtils.isNotEmpty(req.getProductName())) {
                condition.and().andLike(TaskManagement::getProductName, "%" + req.getProductName() + "%");
            }
            // Wiki页面ID - 精确查询
            if (StringUtils.isNotEmpty(req.getSourceKey())) {
                condition.and().andLike(TaskManagement::getSourceKey, "%" + req.getSourceKey() + "%");
            }
            // Wiki页面title名称 - 模糊查询
            if (StringUtils.isNotEmpty(req.getSourceName())) {
                condition.and().andLike(TaskManagement::getSourceName, "%" + req.getSourceName() + "%");
            }
            // 需求提出人 - 精确查询
            if (StringUtils.isNotEmpty(req.getRequester())) {
                condition.and().andEqual(TaskManagement::getRequester, req.getRequester());
            }
            // REQ编号 - 精确查询
            if (StringUtils.isNotEmpty(req.getReqNo())) {
                condition.and().andLike(TaskManagement::getReqNo, "%" + req.getReqNo() + "%");
            }
            // REQ名称 - 模糊查询
            if (StringUtils.isNotEmpty(req.getReqName())) {
                condition.and().andLike(TaskManagement::getReqName, "%" + req.getReqName() + "%");
            }
            // 是否删除 - 精确查询（如果未指定，默认查询未删除的记录）
            if (req.getIsDel() != null) {
                condition.and().andEqual(TaskManagement::getIsDel, req.getIsDel());
            } else {
                condition.and().andEqual(TaskManagement::getIsDel, 0);
            }
            // 创建人 - 精确查询
            if (StringUtils.isNotEmpty(req.getCreatedBy())) {
                condition.and().andEqual(TaskManagement::getCreatedBy, req.getCreatedBy());
            }
            // 更新人 - 精确查询
            if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
                condition.and().andEqual(TaskManagement::getUpdatedBy, req.getUpdatedBy());
            }
            // 创建时间列表 - IN查询
            if (req.getCreatedAtEnd() != null && req.getCreatedAtStart() != null) {
                condition.and().andBetween(TaskManagement::getCreatedAt, req.getCreatedAtStart(), req.getCreatedAtEnd());
            }
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(TaskManagement::getIsDel, 0);
            req = new TaskManagementQueryReq();
        }
        Hints<TaskManagement> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<TaskManagement> list = taskManagementMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据ID查询任务
     * @param id 主键ID
     * @return 任务信息
     */
    public TaskManagement getById(Long id) {
        TaskManagement taskManagement = taskManagementMapper.findByPrimaryKey(id);
        if (taskManagement == null) {
            return null;
        }
        
        // 如果textModel为空，从配置中获取默认值
        if (StringUtils.isNotEmpty(taskManagement.getTextModel())) {
            // 如果textModel不为空，根据value查找对应的label
            String label = getDefaultModelFromConfig("text_model", taskManagement.getTextModel());
            if (StringUtils.isNotEmpty(label)) {
                taskManagement.setTextModel(label);
            }
        }
        
        // 如果vlModel为空，从配置中获取默认值
        if (StringUtils.isNotEmpty(taskManagement.getVlModel())) {
            // 如果vlModel不为空，根据value查找对应的label
            String label = getDefaultModelFromConfig("vl_model", taskManagement.getVlModel());
            if (StringUtils.isNotEmpty(label)) {
                taskManagement.setVlModel(label);
            }
        }
        
        return taskManagement;
    }
    
    /**
     * 从配置中获取默认模型值
     * @param configKey 配置键
     * @param value 模型value值，如果为null则返回第一个默认的label
     * @return 对应的label值，如果配置不存在或解析失败则返回null
     */
    private String getDefaultModelFromConfig(String configKey, String value) {
        try {
            CommonConfig commonConfig = commonConfigService.getByConfigKey(configKey);
            if (commonConfig == null || StringUtils.isEmpty(commonConfig.getConfigValue())) {
                log.warn("未找到配置：{}", configKey);
                return null;
            }
            
            // 解析JSON数组
            JSONArray jsonArray = JSONArray.parseArray(commonConfig.getConfigValue());
            if (jsonArray == null || jsonArray.isEmpty()) {
                log.warn("配置{}的值为空数组", configKey);
                return null;
            }
            
            // 如果传入了value，根据value查找对应的label
            if (StringUtils.isNotEmpty(value)) {
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String itemValue = jsonObject.getString("value");
                    if (value.equals(itemValue)) {
                        return jsonObject.getString("label");
                    }
                }
                log.warn("配置{}中未找到value为{}的项", configKey, value);
                return null;
            } else {
                // 如果未传入value，返回第一个默认的label
                return null;
            }
        } catch (Exception e) {
            log.error("从配置{}获取默认模型值失败", configKey, e);
            return null;
        }
    }

    /**
     * 新增任务
     * @param req 新增参数
     * @return 新增主键ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long save(TaskManagementAddReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        TaskManagement taskManagement = new TaskManagement();
        BeanUtils.copyProperties(req, taskManagement);
        if (CollectionUtils.isNotEmpty(req.getTaskType())) {
            String taskListStr = String.join(",", req.getTaskType());
            taskManagement.setTaskType(taskListStr);
        }
        if (taskManagement.getIsCache() == null) {
            taskManagement.setIsCache(1);
        }
        if (StringUtils.isEmpty(req.getProcessStatus())) {
            taskManagement.setProcessStatus("待处理");
        }
        taskManagement.setCreatedBy(ParameterThreadLocal.getName());
        taskManagement.setUpdatedBy(ParameterThreadLocal.getName());
        taskManagement.setIsDel(0);
        taskManagementMapper.save(taskManagement);
        this.taskRun(taskManagement);
        return taskManagement.getId();
    }

    /**
     * 更新任务
     * @param req 更新参数
     */
    public void update(TaskManagement req) {
        if (req == null) {
            throw new HTestConfigException("请求参数必填！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("任务ID必填！");
        }
        TaskManagement taskManagement = taskManagementMapper.findByPrimaryKey(req.getId());
        BeanUtils.copyProperties(req, taskManagement);
        if (StringUtils.isNotEmpty(req.getReqNo())) {
            String reqName = jiraIssuesService.getJiraReqName(req.getReqNo());
            log.info("获取到reqName:{}", reqName);
            taskManagement.setReqName(reqName);
        }
        taskManagement.setUpdatedBy(ParameterThreadLocal.getName());
        taskManagement.setUpdatedAt(null);
        taskManagementMapper.updateByPrimaryKey(taskManagement);
    }

    /**
     * 删除任务（逻辑删除）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(TaskManagement req) {
        if (req == null) {
            throw new HTestConfigException("请求参数必填！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("任务ID必填！");
        }
        TaskManagement taskManagement = taskManagementMapper.findByPrimaryKey(req.getId());
        if (taskManagement == null) {
            throw new HTestConfigException("任务不存在");
        }
        if ("处理中".equals(taskManagement.getProcessStatus())) {
            throw new HTestConfigException("处理中的任务无法删除！");
        }
        TaskManagement task = new TaskManagement();
        task.setId(req.getId());
        task.setIsDel(1);
        task.setUpdatedBy(ParameterThreadLocal.getName());
        taskManagementMapper.updateByPrimaryKey(task);
    }


    /**
     * 任务调度执行
     * 1. 查询待处理和处理中的任务
     * 2. 检查处理中的任务是否超时，超时则标记为处理完成
     * 3. 将待处理的任务按创建时间排序，取前N个设置为处理中
     */
    @Transactional(rollbackFor = Exception.class)
    public void taskRun(TaskManagement task) {
        // 1. 获取任务配置
        TaskExecuteResp taskExecuteResp = hTestAiComp.sendTaskExecuteRequests(task);
        log.info("taskExecuteResp:{}", taskExecuteResp);
    }
}

