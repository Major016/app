package cn.caijiajia.htestconfig.service;


import cn.caijiajia.htestconfig.domain.TaskExecutionLog;
import cn.caijiajia.htestconfig.domain.TaskManagement;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.TaskManagementMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class HTestAiService {

    @Resource
    private TaskManagementMapper taskManagementMapper;


    public void updateTaskManagement(TaskManagement req) {
        if (req == null) {
            throw new HTestConfigException("请求参数必填！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("任务ID必填！");
        }
        if (StringUtils.isEmpty(req.getProcessStatus())) {
            throw new HTestConfigException("任务状态必填！");
        }
        TaskManagement taskManagement = taskManagementMapper.findByPrimaryKey(req.getId());
        if (taskManagement == null) {
            throw new HTestConfigException("任务不存在");
        }
        BeanUtils.copyProperties(req, taskManagement);
        taskManagement.setUpdatedAt(null);
        taskManagementMapper.updateByPrimaryKey(taskManagement);
    }

    public void updateTaskManagementRunLog(TaskExecutionLog req) {
        log.info("req");
    }
}
