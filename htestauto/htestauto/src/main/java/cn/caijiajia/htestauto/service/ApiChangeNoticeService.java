package cn.caijiajia.htestauto.service;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.common.req.QueryMyTaskListReq;
import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.vo.AddAutoMatedTaskVo;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.api.change.ApiDesign;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffReportDetailDto;
//import cn.caijiajia.apicenter.common.dto.ApiDiffReportDetailDto;
import cn.caijiajia.htestauto.dto.api.ApiInfo;
import cn.caijiajia.htestauto.dto.api.OpType;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffType;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.TaskCaseSourceEnum;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.mapper.TestEntityMapper;
import cn.caijiajia.htestauto.utils.ApiCenterUtils;
import cn.caijiajia.htestauto.utils.DateTimeUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/9/3 20:22
 **/
@Service
@Slf4j
public class ApiChangeNoticeService {

    @Resource
    private TestEntityService testEntityService;
    @Resource
    private ApiCenterService apiCenterService;
    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;
    @Resource
    private TestEntityMapper testEntityMapper;

    @Resource
    private CaseSetInfoService caseSetInfoService;

    @Resource
    private FlowSubCaseService flowSubCaseService;

    @Resource
    private TaskCaseService taskCaseService;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private HTestOneComp hTestOneComp;
    @Resource
    private CaseInfoMapper caseInfoMapper;
    @Resource
    private Configs configs;

    @Resource
    private DingTalkService dingTalkService;

    /**
     * 一天
     */
    private static final Integer DAY_TIME_MILLIS = 24 * 60 * 60 * 1000;

    /**
     * 当本地不存在目标版本时，识别为版本升级：新增本地接口记录，更新涉及用例状态为带维护，同时归集用例并按用例接口+负责人分组创建变更维护任务
     * 当本地存在目标版本时， 识别为版本编辑：更新本地接口记录，更新涉及用例状态为带维护，同时归集用例并按用例接口+负责人分组创建或变更变更维护任务
     *
     * 1、根据api_id和api_version 查询 test_entity
     * 2、生成接口本地化定义 api_content
     * 3、新增test_entity
     * 4、更新test_entity、
     *    更新涉及本接口的全部【单用例、流程用例、流程子用例】状态为待维护、
     *    查询涉及本接口的全部【单用例、流程用例】，并按用例负责人分组创建回归测试任务
     */
    @Transactional(rollbackFor = Exception.class)
    public void handle(String apiDesignStr) {

        //ApiDesign apiDesign = JSONObject.parseObject(apiDesignStr, ApiDesign.class);
        ApiDiffReportDetailDto apiDiffDetail = JSON.parseObject(apiDesignStr, ApiDiffReportDetailDto.class);
        log.info("test-apiDiffReportDetailDto={}", JSON.toJSONString(apiDiffDetail));

        if(apiDiffDetail==null){
            return;
        }

        //设计中新增接口，htestauto不做处理
//        if(apiDesign!=null && OpType.ADD.name().equalsIgnoreCase(apiDesign.getDesignType())){
//            return;
//        }


        //缺少设计，htestauto不做处理 true
        if(apiDiffDetail.getDsLoss()==null||Boolean.TRUE.equals(apiDiffDetail.getDsLoss())){
            return;
        }

        //非设计变更，htestauto不做处理
        if(!ApiDiffType.getDesignChangeTypes().contains(apiDiffDetail.getDiffType())){
            return;
        }
        String apiId = apiDiffDetail.getApiId();
        //设计版本，即为当前版本V2.1
        String currVersion = apiDiffDetail.getDsVersion();
        //api对比版本，基准版本,为生产版本V2.1
        String apiVsVersion = apiDiffDetail.getApiVsVersion();

        //缺少版本信息，htestauto不做处理
        if(StringUtils.isBlank(currVersion)||StringUtils.isBlank(apiVsVersion)){
            return;
        }

        //1、根据api_id和api_version 查询 test_entity
        TestEntity oldEntity = testEntityService.getTestEntityByKey(TestEntityTypeEnum.API, apiId, currVersion);

        //2、生成接口本地化定义 api_content
        //2.1 apicenter获取接口信息

        //preVersion、currVersion都传才有变更
        ApiDocInfo apiWithDiff=null;
        if(configs.getApiDefinitionSwitch()==1){
            apiWithDiff = apiCenterService.getApiWithDiff(apiId, null, currVersion, false);
        }else {
            apiWithDiff = apiCenterService.getApiDetail(apiId, currVersion);
        }
        ApiInfo apiInfo1 = JSON.parseObject(JSON.toJSONString(apiWithDiff), ApiInfo.class);

        //2.2 生成接口本地化定义 api_content
        ApiDefinition apiDefinition = ApiCenterUtils.convert(apiInfo1);
       /* ApiDefinition apiDefinition=null;
        if(configs.getApiDefinitionSwitch()==1){
            apiDefinition = ApiCenterUtils.convert(apiInfo1,1);
        }else {
            apiDefinition= ApiCenterUtils.convert(apiInfo1,0);
        }
*/
        log.info("apiWithDiff={}",JSON.toJSONString(apiWithDiff));
        log.info("apiDefinition={}",JSON.toJSONString(apiDefinition));

        TestEntity testEntity = new TestEntity();
        testEntity.setType(TestEntityTypeEnum.API.getCode());
        testEntity.setAppName(apiInfo1.getContext());
        testEntity.setKey(apiId);
        testEntity.setVersion(currVersion);
        testEntity.setName(apiInfo1.getApiName());
        testEntity.setMethod(apiInfo1.getMethod());
        testEntity.setPath(apiInfo1.getUrl());
        testEntity.setStatus(apiInfo1.getApiStatus().getStatusName());
        testEntity.setContent(JSON.toJSONString(apiInfo1));
        testEntity.setOwner(ParameterThreadLocal.getName());
        testEntity.setDescription(apiInfo1.getApiNote());
        testEntity.setOrg(innerSsoCacheService.getOrgByCommonName(ParameterThreadLocal.getName()));
        testEntity.setApiContent(JSON.toJSONString(apiDefinition));

        //2.3 新增/更新 test_entity
        if (oldEntity == null) {
            testEntityService.save(testEntity);
        }else{
            testEntity.setId(oldEntity.getId());
            testEntityService.update(testEntity);
        }
        //2.4 更新涉及本接口的全部【单用例、流程用例、流程子用例】状态为待维护
        //查询所有用例,状态为待维护
        //流程用例没有entry_id,实际获取到的为【单用例和子用例】
        //todo 当接收到接口变更后，根据接口在归集用例时，仅归集状态为[“已维护"]的用例（注意根据单用例状态和子用例状态进行归集）
        List<CaseInfoDO> caseInfoList = caseInfoService.getByEntityIdAndVersion(apiId, null,CaseStatusEnum.DONE.getCode());
        if(CollectionUtils.isEmpty(caseInfoList)){
            return;
        }

        //子用例没有修改用例状态的操作口？？
        //子用例和单用例
        caseInfoList.forEach(caseInfo -> {
            caseInfo.setStatus(CaseStatusEnum.NOT_READY.getCode());
            caseInfoService.update(caseInfo);
            //todo 更新单用例和流程用例状态为【待维护】的同时，同步更新HTestOne对应用例状态为【Prepare】
            if(CaseTypeEnum.SINGLE.getCode().equals(caseInfo.getType())){
                hTestOneComp.updateCaseInfo(caseInfo);
            }

        });

        //移除所有子用例，加入父用例，最终caseInfoList为单用例+流程用例
        List<CaseInfoDO> subCaseList = caseInfoList.stream()
                .filter(caseInfo -> caseInfo.getType().equals(CaseTypeEnum.SUB.getCode()))
                //.map(CaseInfoDO::getId)
                .collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(subCaseList)){
            //移除子用例,子用例需要改为带维护吗？？
            caseInfoList.removeAll(subCaseList);
            List<Long> subCaseIds = subCaseList.stream().map(CaseInfoDO::getId).collect(Collectors.toList());
            //获取子用例的父用例id，父用例下很多子用例其实接口并没有变更？？
            List<FlowSubCase> flowSubCases = flowSubCaseService.getFlowSubCases(subCaseIds);
            if(CollectionUtils.isNotEmpty(flowSubCases)){
                List<Long> flowCaseIds = flowSubCases.stream().map(FlowSubCase::getCaseId).distinct().collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(flowCaseIds)){
                    List<CaseInfoDO> flowCaseList = caseInfoService.getByIds(flowCaseIds);
                    //流程用例 状态为带维护
                    flowCaseList.forEach(caseInfo -> {
                        caseInfo.setStatus(CaseStatusEnum.NOT_READY.getCode());
                        caseInfoService.update(caseInfo);
                        //todo 更新单用例和流程用例状态为【待维护】的同时，同步更新HTestOne对应用例状态为【Prepare】
                        hTestOneComp.updateCaseInfo(caseInfo);
                    });
                    caseInfoList.addAll(flowCaseList);
                }

            }
        }

        //2.5 查询涉及本接口的全部【单用例、流程用例】，并按用例 负责人分组创建回归测试任务
        Map<String, List<CaseInfoDO>> mapCaseAndOwner = caseInfoList.stream()
                .filter(caseInfo -> !caseInfo.getType().equals(CaseTypeEnum.SUB.getCode()))
                .collect(Collectors.groupingBy(CaseInfoDO::getOwner));

        if(mapCaseAndOwner==null||mapCaseAndOwner.isEmpty()){
            return;
        }

        mapCaseAndOwner.forEach((owner,caseList)->{
            this.creatTask(owner,caseList,testEntity,apiDiffDetail);
        });

    }

    //创建回归任务
    public void creatTask(String owner, List<CaseInfoDO> caseList, TestEntity entity,ApiDiffReportDetailDto apiDesign){

        if(CollectionUtils.isEmpty(caseList)){
            return;
        }
        EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(owner);
        //0 根据当前负责人查询待处理的回归用例
        //已完成的任务重新打开？计划时间如何确认呢=完成时间+一周吗？--暂不打开
        QueryMyTaskListReq req = new QueryMyTaskListReq();
        req.setTypeList(Arrays.asList(TaskTypeEnum.REGRESSION_CHANGED.getName()));
        req.setStatusList(Arrays.asList(TaskStatusEnum.Prepare.getCode(),TaskStatusEnum.Underway.getCode()));
        req.setActorList(ImmutableList.of(owner));
        List<TaskInfoDTO> taskList = taskCaseService.getApiChangedTaskList(req);
        boolean flag = false;
        if(CollectionUtils.isNotEmpty(taskList)){

            for(TaskInfoDTO taskInfo:taskList){

                String tags = taskInfo.getTags();
                if(StringUtils.isBlank(tags)){
                    continue;
                }
                String[] info = tags.split("_");
                if(info.length<2){
                    continue;
                }
                String apiId= info[0];
                String apiVersion = info[1];
                //比较 apiId 和 apiVersion 都相同才插入
                if(!apiId.equals(apiDesign.getApiId())||!apiVersion.equals(apiDesign.getDsVersion())){
                    continue;
                }
                //如果找到了对应的任务，还得判断caseInfo列表是被否包含，不包含就添加进去
                //查询任务对应的用例列表
                QueryTaskCaseReq req1 = new QueryTaskCaseReq();
                req1.setTaskId(taskInfo.getNumber());
                List<CaseInfoTaskStatusDO> caseInfos = caseInfoMapper.getTaskCaseList(req1);
                Map<Long, List<CaseInfoDO>> collect=CollectionUtils.isNotEmpty(caseInfos)?
                        caseInfos.stream().collect(Collectors.groupingBy(CaseInfoDO::getId)):null;
                flag=true;
                caseList.stream().forEach(caseInfo -> {
                    if(collect==null||collect.isEmpty()||!collect.containsKey(caseInfo.getId())){
                        //前面已经变更了2状态为带维护
                        //2.任务和用例绑定
                        taskCaseService.addTaskCaseWithStatus(taskInfo.getNumber(), caseInfo.getId(), TaskCaseSourceEnum.REUSE.getCode(),"System");
                        //3、保存任务和用例执行信息表关联
                        taskCaseRunService.addDefaultData(taskInfo.getNumber(), caseInfo.getId(), caseInfo.getType(), EnvEnum.SIT.name());
                    }else {
                        //已关联任务的用例，要重新修改关联状态为带维护，避免关联状态被翻转过
                        TaskCaseDO taskCaseDO = taskCaseService.getByTaskIdAndCaseId(taskInfo.getNumber(), caseInfo.getId());
                        //当已关联该任务的用例状态不是待维护则再翻转为待维护
                        if(taskCaseDO!=null&&!CaseStatusEnum.NOT_READY.getCode().equals(taskCaseDO.getStatus())){
                            taskCaseDO.setStatus(CaseStatusEnum.NOT_READY.getCode());
                            taskCaseDO.setUpdatedBy(ParameterThreadLocal.getName());
                            taskCaseDO.setUpdatedAt(null);
                            taskCaseService.update(taskCaseDO);
                        }
                    }
                });
                //已存在的任务，发送通知给负责人
                sendApiChangeDingInfo(taskInfo,employeeResp,apiDesign);
                return;
            }

        }
        //如果没有找到接口对应的任务，或者任务列表为空
        if(!flag||CollectionUtils.isEmpty(taskList)){
            //1.调用htestone创建回归任务
            AddAutoMatedTaskVo autoMatedTaskVo = buildTask(owner,TaskTypeEnum.REGRESSION_CHANGED.getName(), entity,apiDesign);
            Long taskId = hTestOneComp.addTask(autoMatedTaskVo);
            if(taskId==null){
                log.error("创建回归任务失败，taskId=null");
                return;
            }
            log.info("变更任务创建成功task={},caseList为{}",taskId,caseList);
            //2.任务和用例绑定
            caseList.forEach(caseInfo -> {
                taskCaseService.addTaskCaseWithStatus(taskId, caseInfo.getId(), TaskCaseSourceEnum.REUSE.getCode(),"System");
                //3、保存任务和用例执行信息表关联
                taskCaseRunService.addDefaultData(taskId, caseInfo.getId(), caseInfo.getType(), EnvEnum.SIT.name());
            });

            TaskInfoDTO taskInfo = JavaBeanUtils.copyBean(autoMatedTaskVo, TaskInfoDTO.class, task -> task.setNumber(taskId));
            //新建任务，发送通知给负责人
            sendApiChangeDingInfo(taskInfo,employeeResp,apiDesign);
        }

    }

    /**
     * 发送钉钉通知
     * @param employeeResp 用户信息
     */
    private void sendApiChangeDingInfo(TaskInfoDTO task,EmployeeResp employeeResp,ApiDiffReportDetailDto apiDesign) {
        Map<String, Object> params = new HashMap<>();
        params.put("noticeName", "自动化测试回归任务通知");
        params.put("taskId", task.getNumber());
        params.put("taskName", task.getName());
        params.put("taskType", TaskTypeEnum.getDescriptionByName(task.getType()));
        params.put("taskOwner", employeeResp.getName());
        params.put("appName",apiDesign.getContext());
        params.put("apiPath",apiDesign.getMethod()+" "+apiDesign.getUrl());
        //params.put("method",entity.getMethod());
        //变更版本：V1.0 -> V1.1
        if(StringUtils.isBlank(apiDesign.getApiVsVersion())||StringUtils.isBlank(apiDesign.getDsVersion())){
            log.warn("apiVsVersion||dsVersion为空,{}",apiDesign);
            return;
        }
        params.put("apiVersion",apiDesign.getApiVsVersion()+" -> "+apiDesign.getDsVersion());
        params.put("startAt",DateTimeUtils.formatTimeStampToDatetime(task.getPlannedStartTime()));
        params.put("endAt",DateTimeUtils.formatTimeStampToDatetime(task.getPlannedEndTime()));
        if (TaskTypeEnum.REGRESSION_CHANGED.getName().equals(task.getType())) {
            Map<String, Object> sengGroupMarkdownMessage = new HashMap<>(params);
            dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.AUTOMATED_API_CHANGED_INFO.getKey(),
                    employeeResp.getUserId(), sengGroupMarkdownMessage);
        }
    }

    // 任务名 url-name：V1.1 -> V1.2  当name为空字符串时，url：V1.1 -> V1.2
    // aresplus/api/aiassist/config/query-AI辅助配置查询：V1.0→V1.1
    public static String taskNameFormat= "%s：%s";

    public AddAutoMatedTaskVo buildTask(String owner, String taskType,TestEntity entity,ApiDiffReportDetailDto apiDesign) {

        AddAutoMatedTaskVo autoMatedTaskVo = new AddAutoMatedTaskVo();
        Long currentTime = System.currentTimeMillis();

        //name=StringUtils.isBlank(name)?entity.getPath():name;
        //name:url-name：V1.0 -> V1.1
        if(StringUtils.isBlank(apiDesign.getApiVsVersion())||StringUtils.isBlank(apiDesign.getDsVersion())){
            log.warn("创建任务：apiVsVersion||dsVersion为空,{}",apiDesign);
            throw new HTestAutoException("创建任务失败：apiVsVersion||dsVersion为空");
        }
        String name=StringUtils.isBlank(entity.getName())?
                entity.getPath():entity.getPath()+"-"+entity.getName();

        String apiVersion=apiDesign.getApiVsVersion()+" -> "+apiDesign.getDsVersion();

        //Tags取什么？取变更接口定义的Id_版本号
        autoMatedTaskVo.setTags(apiDesign.getApiId()+"_"+apiDesign.getDsVersion());
        //autoMatedTaskVo.setName(name + '_' + TaskTypeEnum.getDescriptionByName(taskType) + '_' + formatTimeStampToDatetime(currentTime));
        autoMatedTaskVo.setName(String.format(taskNameFormat,name,apiVersion));
        autoMatedTaskVo.setStatus(TaskStatusEnum.Prepare.getCode());
        autoMatedTaskVo.setType(taskType);
        autoMatedTaskVo.setPlannedStartTime(currentTime);
        //获取计划周期参数：默认配置为14
        Integer apiChangeTaskCycle = configs.getApiChangeTaskCycle();
        apiChangeTaskCycle=apiChangeTaskCycle==null?14:apiChangeTaskCycle;
        autoMatedTaskVo.setPlannedEndTime(currentTime + apiChangeTaskCycle * DAY_TIME_MILLIS);
        autoMatedTaskVo.setPlannedManhour(8.0f);
        //得分组的，每一个人一个接口一个测试任务
        autoMatedTaskVo.setActor(owner);
        //String drNo = apiDesign.getDrNo();
        //String reqNo=apiDesign.getReqNo();
        //autoMatedTaskVo.setDescription(reqNo==null?drNo:reqNo+"，"+drNo);
        return autoMatedTaskVo;
    }


    /**
     * 不能单纯变更版本因为接口定义也发生了变化
     * 更新本地接口版本+更新涉及用例的接口版本号
     * apiVsVersion：基准版本【正式版本】
     * apiVersion：新版本
     * dsVersion：在上线阶段时，如果不缺少设计，当时的设计版本
     * 1、接口新增时，apiVsVersion为“”，新版本号有
     * 2、接口下线时，apiVsVersion有值，新版本号为“”
     * 3、接口升级时，apiVsVersion和 apiVsVersion 都有
     *
     *
     * @param dto
     */
    @Transactional(rollbackFor = Exception.class)
    public void handlePubish(ApiDiffReportDetailDto dto){

        //api版本，新版本，当前发布版本
        String apiVersion = dto.getApiVersion();
        //api对比版本，基准版本
        String apiVsVersion = dto.getApiVsVersion();
        //api设计版本，在上线阶段时，如果不缺少设计，当时的设计版本
        String dsVersion = dto.getDsVersion();

        //设计版本不存在，则不处理
        if(StringUtils.isBlank(dsVersion)){
            return;
        }

        //api——Id
        String apiId = dto.getApiId();

        if(StringUtils.isBlank(apiVersion)||StringUtils.isBlank(apiId)){
            return;
        }
        //1、更新本地接口版本号+更新涉及用例的接口版本号
        //查询apiVsVersion版本的test_entity,case_info并更新版本号
        TestEntity oldEntity = testEntityService.getTestEntityByKey(TestEntityTypeEnum.API, apiId, dsVersion);
        if(oldEntity==null){
            return;
        }
        oldEntity.setVersion(apiVersion);
        //1.1 更新接口定义
        ApiDocInfo apiWithDiff=null;
        if(configs.getApiDefinitionSwitch()==1){
            apiWithDiff = apiCenterService.getApiWithDiff(apiId, null, apiVersion, false);
        }else {
            apiWithDiff = apiCenterService.getApiDetail(apiId, apiVersion);
        }
        ApiInfo apiInfo1 = JSON.parseObject(JSON.toJSONString(apiWithDiff), ApiInfo.class);
        //生成接口本地化定义 api_content
        ApiDefinition apiDefinition = ApiCenterUtils.convert(apiInfo1);
        oldEntity.setContent(JSON.toJSONString(apiInfo1));
        oldEntity.setApiContent(JSON.toJSONString(apiDefinition));

        //查询一下新的正式版本Vx+1.0，如果存在，则直接更新正式的版本Vx+1.0；不存在，则将设计版本Vx.1更新为Vx+1.0
        //多加一步查询操作，避免库中存在俩正式版本
        TestEntity newEntity = testEntityService.getTestEntityByKey(TestEntityTypeEnum.API, apiId, apiVersion);
        if(newEntity!=null){
            oldEntity.setId(newEntity.getId());
        }

        oldEntity.setUpdatedAt(null);
        testEntityService.update(oldEntity);

        //1.2 查询所有用例,更新涉及用例的接口版本号
        //流程用例没有entry_id,实际获取到的为【单用例和子用例】
        List<CaseInfoDO> caseInfoList = caseInfoService.getByEntityIdAndVersion(apiId, dsVersion,null);
        if(CollectionUtils.isEmpty(caseInfoList)){
            return;
        }
        //子用例和单用例
        caseInfoList.forEach(caseInfo -> {
            caseInfo.setEntityVersion(apiVersion);
            caseInfoService.update(caseInfo);
        });

    }

    public void addTask(String owner,TestEntity entity,ApiDiffReportDetailDto apiDesign) {
        AddAutoMatedTaskVo autoMatedTaskVo = buildTask(owner,TaskTypeEnum.REGRESSION_CHANGED.getName(), entity,apiDesign);
        Long taskId = hTestOneComp.addTask(autoMatedTaskVo);
    }
}
