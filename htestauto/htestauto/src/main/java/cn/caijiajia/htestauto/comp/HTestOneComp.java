package cn.caijiajia.htestauto.comp;

import cn.caijiajia.htestauto.appdto.TaskListPageInfo;
import cn.caijiajia.htestauto.common.req.OtherTaskTurnOffReq;
import cn.caijiajia.htestauto.common.req.QueryMyTaskListReq;
import cn.caijiajia.htestauto.common.resp.HTestOneResp;
import cn.caijiajia.htestauto.common.vo.AddAutoMatedTaskVo;
import cn.caijiajia.htestauto.common.vo.ScopeInfoVO;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.appdto.SyncCaseInfoDTO;
import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import cn.caijiajia.htestauto.dto.enums.HtestOneCaseTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.mapper.TaskCaseRunMapper;
import cn.caijiajia.htestauto.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Component
@Slf4j
public class HTestOneComp {

    @Value("${htestone.host}")
    private String host;

    @Autowired
    private CaseInfoMapper caseInfoMapper;

    @Autowired
    private TaskCaseRunMapper taskCaseRunMapper;

    /** 新增任务
     * @return 返回任务编号
     * */
    public Long addTask(AddAutoMatedTaskVo taskVo) {
        String path = "/test/task/api/add";
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(taskVo));
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        Object data = hTestOneResp.getData();
        if(data==null) {
            return null;
        }
        return Long.parseLong(String.valueOf(data));
    }

    /** 获取任务信息 */
    public TaskInfoDTO getTaskInfo(Long taskId) {
        String path = "/test/task/api/" + taskId;
        String resp = HttpClientUtils.doGet(host + path, null, null);
        log.info("查询任务信息,id={},resp={}", taskId, resp);
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        Object data = hTestOneResp.getData();
        return JSON.parseObject(JSON.toJSONString(data), TaskInfoDTO.class);
    }

    /** 查询我的任务列表,分页 */
    public Object getMyTaskList(QueryMyTaskListReq query) {
        String path = "/test/task/api/list/all/v2";
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(query));
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        return hTestOneResp.getData();
    }

    /** 查询我的任务列表,分页 */
    public TaskListPageInfo getAssetsTaskList(QueryMyTaskListReq query) {
        String path = "/test/task/api/list/all/v2";
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(query));
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        TaskListPageInfo taskListPageInfo = JSON.parseObject(JSON.toJSONString(hTestOneResp.getData()), TaskListPageInfo.class);

        if (taskListPageInfo != null && taskListPageInfo.getList() != null && CollectionUtils.isNotEmpty(taskListPageInfo.getList())) {
            taskListPageInfo.getList().forEach(item->{
                List<TaskCaseRunDO> taskCaseRunList =taskCaseRunMapper.getByTaskId(item.getNumber());
                if (CollectionUtils.isNotEmpty(taskCaseRunList)) {
                    int total = taskCaseRunList.size();
                    int success = Math.toIntExact(taskCaseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                    item.setPassRate(total == 0 ? 0.0 :  (double) success/total);
                    item.setSuccess(success);
                    item.setTotal(total);
                } else {
                    item.setPassRate(0.0);
                    item.setSuccess(0);
                    item.setTotal(0);
                }
            });
            return taskListPageInfo;
        }
        return taskListPageInfo;
    }

    /** 同步修改用例基本信息 */
    @Async
    public void updateCaseInfo(CaseInfoDO caseInfoDO) {
        CaseInfoDO caseInfo = caseInfoMapper.getById(caseInfoDO.getId());
        String path = "/test/case/api/edit/" + caseInfoDO.getId();
        SyncCaseInfoDTO syncCaseInfoDTO = new SyncCaseInfoDTO();
        BeanUtils.copyProperties(caseInfoDO, syncCaseInfoDTO);
    /*    if (caseInfoDO.getType() != null) {
            if (caseInfoDO.getType() == 1) {
                syncCaseInfoDTO.setType("automated_single");
            } else if (caseInfoDO.getType() == 2) {
                syncCaseInfoDTO.setType("automated");
            }
        }*/

        HtestOneCaseTypeEnum testOneTypeEnum = HtestOneCaseTypeEnum.getCaseTypeEnum(caseInfo.getType(), caseInfo.getEntityType());
        syncCaseInfoDTO.setType(testOneTypeEnum.getCode());

        syncCaseInfoDTO.setMaintainer(caseInfoDO.getOwner());
        syncCaseInfoDTO.setRemark(caseInfoDO.getDescription());
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(syncCaseInfoDTO));
        log.info("同步修改htestone用例信息,syncCaseInfoDTO={},caseInfo={},resp={}", JSON.toJSONString(syncCaseInfoDTO),
                JSON.toJSONString(caseInfo), resp);
    }

    /** 根据模块名称搜索模块 */
    public List<ScopeInfoVO> queryScopeNyName(String name) {
        String path = "/test/scope/api/get/1/20";
        Map<String, String> param = new HashMap<>();
        param.put("name", name);
        String resp = HttpClientUtils.doGet(host + path, param, null);
        log.info("查询htestone模块列表,resp={}", resp);
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        return JSON.parseArray(JSON.toJSONString(hTestOneResp.getData()), ScopeInfoVO.class);
    }


    /**
     * CICD，定时任务状态翻转
     * */
    public void turnOffTask(OtherTaskTurnOffReq req) {
        String path = "/test/task/other/turnoff";
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(req));
        log.info("同步修改HTestOne任务状态,number={},resp={}", req.getNumber(), resp);
    }

    public List<TaskInfoDTO> getAllTaskInfo(QueryMyTaskListReq query) {

        String path = "/test/task/api/list/all";
        String resp = HttpClientUtils.doPostJson(host + path, null, null, JSON.toJSONString(query));
        log.info("查询回归测试-接口变更任务信息,resp={}", resp);
        HTestOneResp hTestOneResp = JSON.parseObject(resp, HTestOneResp.class);
        Object data = hTestOneResp.getData();
        if(data==null){
            return null;
        }
        return JSON.parseArray(JSON.toJSONString(data), TaskInfoDTO.class);
    }

}
