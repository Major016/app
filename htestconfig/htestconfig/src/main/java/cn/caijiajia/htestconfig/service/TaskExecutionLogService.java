package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.TaskExecutionLogQueryReq;
import cn.caijiajia.htestconfig.domain.TaskExecutionLog;
import cn.caijiajia.htestconfig.dto.OssFileContentResp;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.TaskExecutionLogMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

/**
 * 任务执行日志服务
 */
@Service
@Slf4j
public class TaskExecutionLogService {

    @Resource
    private TaskExecutionLogMapper taskExecutionLogMapper;

    @Resource
    private OssStorageService ossStorageService;

    /**
     * 分页查询执行日志
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 执行日志分页结果
     */
    public PageInfo<TaskExecutionLog> queryList(TaskExecutionLogQueryReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<TaskExecutionLog> condition = new Condition<>(TaskExecutionLog.class);

        if (req.getTaskId() != null) {
            condition.and().andEqual(TaskExecutionLog::getTaskId, req.getTaskId());
        }
        if (req.getProcessId() != null) {
            condition.and().andEqual(TaskExecutionLog::getProcessId, req.getProcessId());
        }
        if (req.getProcessType() != null) {
            condition.and().andEqual(TaskExecutionLog::getProcessType, req.getProcessType());
        }
        if (req.getProcessResult() != null) {
            condition.and().andEqual(TaskExecutionLog::getProcessResult, req.getProcessResult());
        }
        if (StringUtils.isNotEmpty(req.getDataType())) {
            condition.and().andEqual(TaskExecutionLog::getDataType, req.getDataType());
        }

        Hints<TaskExecutionLog> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);
        List<TaskExecutionLog> list = taskExecutionLogMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据任务ID查询所有执行日志
     * @param taskId 任务ID
     * @return 执行日志列表
     */
    public List<TaskExecutionLog> listByTaskId(Long taskId) {
        Condition<TaskExecutionLog> condition = new Condition<>(TaskExecutionLog.class);
        condition.and().andEqual(TaskExecutionLog::getTaskId, taskId);
        Hints<TaskExecutionLog> hints = new Hints<>();
        hints.addSort("start_time", Direction.DESC);
        return taskExecutionLogMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据任务ID和处理类型查询执行日志
     * @param taskId 任务ID
     * @param processType 处理类型
     * @return 执行日志列表
     */
    public List<TaskExecutionLog> listByTaskIdAndProcessType(Long taskId, Integer processType) {
        Condition<TaskExecutionLog> condition = new Condition<>(TaskExecutionLog.class);
        condition.and().andEqual(TaskExecutionLog::getTaskId, taskId);
        condition.and().andEqual(TaskExecutionLog::getProcessType, processType);
        Hints<TaskExecutionLog> hints = new Hints<>();
        hints.addSort("start_time", Direction.DESC);
        return taskExecutionLogMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 根据ID查询执行日志
     * @param id 主键ID
     * @return 执行日志信息
     */
    public TaskExecutionLog getById(Long id) {
        return taskExecutionLogMapper.findByPrimaryKey(id);
    }

    /**
     * 新增执行日志
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(TaskExecutionLog req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        if (req.getProcessResult() == null) {
            req.setProcessResult(0);
        }
        taskExecutionLogMapper.save(req);
        return req.getId();
    }

    /**
     * 更新执行日志
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, TaskExecutionLog req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        taskExecutionLogMapper.updateByPrimaryKey(req);
    }

    /**
     * 删除执行日志
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        taskExecutionLogMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据ID获取OSS文件内容
     * @param id 执行日志ID
     * @return OSS文件内容响应
     */
    public OssFileContentResp getOssResultById(Long id) {
        // 参数校验
        if (id == null) {
            log.warn("获取OSS文件详情失败：执行日志ID为空");
            throw new HTestConfigException("执行日志ID不能为空");
        }

        // 查询执行日志
        TaskExecutionLog taskExecutionLog = getById(id);
        if (log == null) {
            throw new HTestConfigException("执行日志不存在，ID: " + id);
        }

        // 获取OSS路径
        String ossPath = taskExecutionLog.getOssPath();
        if (StringUtils.isBlank(ossPath)) {
            return new OssFileContentResp();
        }

        log.info("开始从OSS读取文件，执行日志ID={}，OSS路径={}", id, ossPath);

        try {
            // 从OSS读取文件内容
            String content = ossStorageService.readFileContentAsString(ossPath);
            
            // 根据文件扩展名判断文件类型
            String fileType = getFileTypeFromPath(ossPath);
            
            OssFileContentResp resp = new OssFileContentResp();
            resp.setFileType(fileType);
            resp.setContent(content != null ? content : "");
            resp.setFilePath(ossPath);
            
            log.info("成功从OSS读取文件，执行日志ID={}，文件类型={}，内容长度={}", 
                    id, fileType, content != null ? content.length() : 0);
            
            return resp;
        } catch (IOException e) {
            log.error("从OSS读取文件失败，执行日志ID={}，OSS路径={}，错误信息={}", 
                    id, ossPath, e.getMessage(), e);
            throw new HTestConfigException("读取OSS文件失败：" + e.getMessage() + "，OSS路径: " + ossPath);
        } catch (Exception e) {
            log.error("获取OSS文件详情时发生未知错误，执行日志ID={}，OSS路径={}", id, ossPath, e);
            throw new HTestConfigException("获取OSS文件详情失败：" + e.getMessage());
        }
    }

    /**
     * 从文件路径中提取文件类型
     * @param filePath 文件路径
     * @return 文件类型（json、md等）
     */
    private String getFileTypeFromPath(String filePath) {
        if (StringUtils.isBlank(filePath)) {
            return "unknown";
        }
        
        int lastDotIndex = filePath.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == filePath.length() - 1) {
            return "unknown";
        }
        
        String extension = filePath.substring(lastDotIndex + 1).toLowerCase();
        // 支持常见的文件类型
        switch (extension) {
            case "json":
                return "json";
            case "md":
            case "markdown":
                return "md";
            case "txt":
                return "txt";
            default:
                return extension;
        }
    }
}

