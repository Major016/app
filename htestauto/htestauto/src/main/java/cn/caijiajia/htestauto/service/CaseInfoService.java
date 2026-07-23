package cn.caijiajia.htestauto.service;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.AddCaseVO;
import cn.caijiajia.htestauto.common.vo.CaseAndCaseSetInfoVO;
import cn.caijiajia.htestauto.common.vo.CaseDetailVO;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.feignclient.CaseApiDataFeignClient;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.mapper.TaskCaseMapper;
import cn.caijiajia.htestauto.mapper.TaskCaseRunMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/20
 */
@Slf4j
@Service
public class CaseInfoService {

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private TaskCaseService taskCaseService;

    @Resource
    private FlowSubCaseService flowSubCaseService;

    @Autowired
    private CaseApiDataFeignClient caseApiDataFeignClient;

    @Resource
    private EntryInfoService entryInfoService;

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private CaseDataAssertService caseDataAssertService;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private EntryInfoParamService entryInfoParamService;

    @Resource
    private HTestOneComp hTestOneComp;
    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private TestEntityService testEntityService;

    @Resource
    private CaseDataActionService caseDataActionService;

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    @Resource
    private CaseDataWebService caseDataWebService;

    @Resource
    private TaskCaseMapper taskCaseMapper;

    @Resource
    private ApiCenterService apiCenterService;


    public List<CaseInfoDO> getByIds(List<Long> ids) {
        return CollectionUtils.isEmpty(ids) ? Collections.emptyList() : caseInfoMapper.getByIds(ids);
    }

    public CaseInfoDO getById(Long id) {
        return caseInfoMapper.getById(id);
    }

    public CaseDetailVO getCaseDetail(Long id) {
        CaseDetailVO result = new CaseDetailVO();
        CaseInfoDO caseInfoDO = this.getById(id);
        BeanUtils.copyProperties(caseInfoDO, result);
        result.setId(caseInfoDO.getId());
        if (StringUtils.isNotEmpty(caseInfoDO.getEnv())) {
            result.setEnvList(Arrays.asList(caseInfoDO.getEnv().split(",")));
        }
        //获取测试对象，获取请求入口
        result.setEntityName(this.getCaseEntityName(caseInfoDO));
        //获取请求入口信息
        if (caseInfoDO.getEntryId() != null) {
            EntryInfo entryInfo = entryInfoService.getById(caseInfoDO.getEntryId());
            result.setEntryName(entryInfo.getName());
        }
        return result;
    }

    public PageInfo<CaseInfoTaskStatusDO> getTaskCaseList(QueryTaskCaseReq query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<CaseInfoTaskStatusDO> caseInfoDOList = caseInfoMapper.getTaskCaseList(query);

        PageInfo<CaseInfoTaskStatusDO> pageInfo = CommonRespUtils.buildPageResult(caseInfoDOList);

        TaskInfoDTO taskInfo = hTestOneComp.getTaskInfo(query.getTaskId());
        if(taskInfo==null){
            throw new HTestAutoException("任务不存在！");
        }
        if(TaskTypeEnum.REGRESSION_CHANGED.name().equalsIgnoreCase(taskInfo.getType())){

            pageInfo.getList().forEach(item->{
                //前端只读取status的值
                //所以，将变更任务的关联状态taskCaseStatus，赋值给状态status，供前端展示
                //其他任务不做处理，展示用例的status即可
               item.setStatus(item.getTaskCaseStatus());
            });
        }

        return pageInfo;
    }

    /** 查询所有用例 */
    public PageInfo<CaseInfoDO> queryAllCase(QueryAllCaseReq query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        if (CollectionUtils.isEmpty(query.getTypeList())) {
            query.setTypeList(ImmutableList.of(CaseTypeEnum.SINGLE.getCode(), CaseTypeEnum.FLOW.getCode()));
        }
        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.queryAllCase(query);
        if (CollectionUtils.isNotEmpty(caseInfoDOList)) {
            List<Long> caseIds = caseInfoDOList.stream().map(CaseInfoDO::getId).collect(Collectors.toList());
            List<FlowSubCase> subCaseList = flowSubCaseService.getByCaseIds(caseIds);
            // 按照caseId分组, 计算出subCaseId个数
            Map<Long, Long> subCaseMap = subCaseList.stream().collect(Collectors.groupingBy(FlowSubCase::getCaseId, Collectors.counting()));
            caseInfoDOList.forEach(item -> {
                // 获取用例关联的子用例个数
                item.setSubCases(subCaseMap.get(item.getId()) == null ? 0 : subCaseMap.get(item.getId()).intValue());
            });
            return PageInfo.of(caseInfoDOList);
        }
        return CommonRespUtils.buildPageResult(caseInfoDOList);
    }

    /** 查询所有用例，以及是否关联执行集信息 */
    public PageInfo<CaseAndCaseSetInfoVO> queryAllCaseCaseSet(QueryAllCaseReq query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        if (CollectionUtils.isEmpty(query.getTypeList())) {
            query.setTypeList(ImmutableList.of(CaseTypeEnum.SINGLE.getCode(), CaseTypeEnum.FLOW.getCode()));
        }
        List<CaseAndCaseSetInfoVO> caseAndCaseSetInfoVOList = caseInfoMapper.queryAllCaseCaseSet(query);
        return CommonRespUtils.buildPageResult(caseAndCaseSetInfoVOList);
    }

    /** 修改用例基本信息 */
    public void updateCaseInfo(CaseBaseReq req) {
        CaseInfoDO caseInfoDO = new CaseInfoDO();
        BeanUtils.copyProperties(req, caseInfoDO);
        if (StringUtils.isNotEmpty(req.getNodePath())) {
            caseInfoDO.setScopeName(req.getNodePath());
        }
        if (StringUtils.isNotEmpty(req.getNodeId())) {
            caseInfoDO.setScopeId(req.getNodeId());
        }
        //设置用例类型、测试对象类型
        log.info("addCaseVO={}", req);
        if(StringUtils.isNotEmpty(req.getTestOneType())){
            HtestOneCaseTypeEnum testOneEnum = HtestOneCaseTypeEnum.getTestOneEnumByCode(req.getTestOneType());
            if(testOneEnum != null){
                caseInfoDO.setType(testOneEnum.getCaseTypeEnum().getCode());
                caseInfoDO.setEntityType(testOneEnum.getEntityTypeEnum().getCode());
            }
        }
        caseInfoDO.setId(req.getCaseId());
        caseInfoDO.setUpdatedBy(req.getOwner());
        caseInfoMapper.update(caseInfoDO);
        // 如果是流程用例，还需要更新子用例
        List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseId(req.getCaseId());
        if (CollectionUtils.isNotEmpty(flowSubCases)) {
            flowSubCases.forEach(flowSubCase -> {
                UpdateCaseNodeReq updateCaseNodeReq = new UpdateCaseNodeReq();
                BeanUtils.copyProperties(req, updateCaseNodeReq);
                updateCaseInfoDo(flowSubCase.getSubCaseId(), updateCaseNodeReq);
            });
        }
    }

    /** 任务中新增用例 */
    @Transactional(rollbackFor = Exception.class)
    public Long addTaskCase(AddCaseVO addCaseVO) {
        CaseInfoDO caseInfoDO = new CaseInfoDO();
        BeanUtils.copyProperties(addCaseVO, caseInfoDO);
        caseInfoDO.setStatus(CaseStatusEnum.INIT.getCode());
        caseInfoDO.setCreatedBy(addCaseVO.getOwner());
        caseInfoDO.setUpdatedBy(addCaseVO.getOwner());
        // nodePath新增到scopeName
        if (StringUtils.isNotEmpty(addCaseVO.getNodePath())) {
            caseInfoDO.setScopeName(addCaseVO.getNodePath());
        }
        if (StringUtils.isNotEmpty(addCaseVO.getNodeId())) {
            caseInfoDO.setScopeId(addCaseVO.getNodeId());
        }
        //设置用例类型、测试对象类型
        log.info("addCaseVO={}", addCaseVO);
        if(StringUtils.isNotEmpty(addCaseVO.getTestOneType())){
            HtestOneCaseTypeEnum testOneEnum = HtestOneCaseTypeEnum.getTestOneEnumByCode(addCaseVO.getTestOneType());
            if(testOneEnum != null){
                caseInfoDO.setType(testOneEnum.getCaseTypeEnum().getCode());
                caseInfoDO.setEntityType(testOneEnum.getEntityTypeEnum().getCode());
            }
        }
        //1.新增用例
        caseInfoMapper.add(caseInfoDO);
        //2.保存任务和用例的关联
        taskCaseService.addTaskCase(addCaseVO.getTaskId(), caseInfoDO.getId(), addCaseVO.getSource(), addCaseVO.getOwner());
        //3、保存任务和用例执行信息表关联
        taskCaseRunService.addDefaultData(addCaseVO.getTaskId(), caseInfoDO.getId(), addCaseVO.getType(), EnvEnum.SIT.name());

        //4、复制单用例或流程子用例到流程用例下
        //为流程用例才复制子用例，且此时复制的caseId存在，因为可能复用的是老的自动化用例，则在htestauto中新增用例，此时不存在旧的caseId
        if(caseInfoDO.getType()==2&&addCaseVO.getCaseId()!=null){
            List<FlowSubCase> subCaseList = flowSubCaseService.getByCaseId(addCaseVO.getCaseId());
            if(CollectionUtils.isNotEmpty(subCaseList)){
                List<Long> subCaseIds = subCaseList.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList());
               if(CollectionUtils.isNotEmpty(subCaseIds)){
                   //复制流程子用例到流程用例下
                   copySingleAndSubCase(
                           FlowSubCaseSortReq.builder()
                           .id(caseInfoDO.getId())
                           .subCaseIds(subCaseIds)
                           .build()
                   );
               }
            }

        }


        return caseInfoDO.getId();
    }

    /** 保存任务和用例关联 */
    public void attachTaskCase(AttachTaskCaseReq req) {
        //去重处理，避免重复关联

        /*List<TaskCaseDO> taskCaseDOList = taskCaseService.getByTaskId(req.getTaskId());
        Set<Long> oldCaseIdSet = taskCaseDOList.stream().map(TaskCaseDO::getCaseId).collect(Collectors.toSet());
        List<CaseBaseReq> newCases = req.getCaseBases().stream()
                .filter(caseBase -> !oldCaseIdSet.contains(caseBase.getCaseId()))
                .collect(Collectors.toList());*/

        AttachTaskCaseReq req2 = new AttachTaskCaseReq();
        req2.setTaskId(req.getTaskId());
        req2.setSource(req.getSource());
//        req2.setCaseBases(newCases);
        req2.setCaseBases(req.getCaseBases());
        taskCaseService.addTaskCase(req2);

    }

    /** 移除任务和用例关联 */
    public List<Long> unAttachTaskCase(Long taskId, List<Long> caseIds) {
        return taskCaseService.deleteTaskCase(taskId, caseIds);
    }

    /** 移除任务关联用例：关系解绑 */
    public void removeTaskCase(Long taskId, List<Long> caseIds) {
        if (taskId == null || CollectionUtils.isEmpty(caseIds)) {
            return ;
        }

        //解除当前关联：task-case
        //1、任务-用例设计表删除记录
        taskCaseMapper.deleteTaskCase(taskId, caseIds);

        //2、删除用例执行信息表 taskCaseRun
        if(CollectionUtils.isNotEmpty(caseIds)){
            caseIds.forEach(caseId -> taskCaseRunMapper.deleteByTaskIdAndCaseId(taskId,caseId));
        }

    }





    /** 删除用例，同时删除该用例和任务的关联 */
    public void deleteCase(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        //如果存在子用例，也需要删除
        //case_info、task_case、task_case_run、flow_sub_case、case_data、case_data_action、case_data_assert、task_case_run_log
        //确认子用例是否会成为流程用例的父用例
        List<FlowSubCase> flowSubCase = flowSubCaseService.getByCaseIds(caseIds);
        if(CollectionUtils.isNotEmpty(flowSubCase)){
            //收集子用例的caseId
            List<Long> subCaseIds = flowSubCase.stream()
                    .filter(sub -> Objects.nonNull(sub.getSubCaseId()))
                    .map(FlowSubCase::getSubCaseId)
                    .collect(Collectors.toList());
            //在批量删除子用例信息
            caseInfoMapper.deleteByIds(subCaseIds);
            caseDataService.deleteByCaseIds(subCaseIds);
            caseDataActionService.deleteByCaseIds(subCaseIds);
            caseDataAssertService.deleteByCaseIds(subCaseIds);
            taskCaseRunLogService.deleteByCaseIds(subCaseIds);
        }
        //删除
        caseInfoMapper.deleteByIds(caseIds);
        taskCaseService.deleteByCaseIds(caseIds);
        //删除taskCaseRun表、flow_sub_case、caseDate、caseDataAssert、caseDataAction、taskCaseRunLog
        taskCaseRunService.deleteByCaseIds(caseIds);
        flowSubCaseService.deleteByCaseIds(caseIds);
        caseDataService.deleteByCaseIds(caseIds);
        caseDataAssertService.deleteByCaseIds(caseIds);
        caseDataActionService.deleteByCaseIds(caseIds);
        taskCaseRunLogService.deleteByCaseIds(caseIds);
    }

    /** 编辑用例基本信息，当测试对象变更时，处理对应的用例数据 */
    public void updateCaseInfo(EditCaseInfoReq req) {
        CaseInfoDO originCase = caseInfoMapper.getById(req.getId());
        if (CaseTypeEnum.FLOW.getCode().equals(originCase.getType()) && CaseTypeEnum.SINGLE.getCode().equals(req.getType())) {
            List<FlowSubCase> subCaseList = flowSubCaseService.getByCaseId(req.getId());
            if (CollectionUtils.isNotEmpty(subCaseList)) {
                throw new HTestAutoException("子用例非空的流程用例，不支持修改用例类型！");
            }
        }
        if (CaseTypeEnum.SINGLE.getCode().equals(originCase.getType()) && originCase.getEntityId() != null
                && CaseTypeEnum.FLOW.getCode().equals(req.getType())) {
            throw new HTestAutoException("测试对象非空的单用例，不支持修改用例类型！");
        }
        if (StringUtils.isNotEmpty(originCase.getEntityId()) && req.getEntityType() != null
                && !originCase.getEntityType().equals(req.getEntityType())) {
            throw new HTestAutoException("不支持修改测试对象类型！");
        }
        CaseInfoDO caseInfoDO = new CaseInfoDO();
        BeanUtils.copyProperties(req, caseInfoDO);
        caseInfoDO.setId(req.getId());
        //负责人有修改，同步修改负责组
        if (!StringUtils.equals(originCase.getOwner(), caseInfoDO.getOwner())) {
            caseInfoDO.setOrg(innerSsoCacheService.getOrgByCommonName(caseInfoDO.getOwner()));
        }
        caseInfoDO.setUpdatedBy(ParameterThreadLocal.getName());
        caseInfoMapper.update(caseInfoDO);

        //2、编辑用例类型，同步修改case_run表的用例类型
        if(req.getType()!=null&&originCase.getType()!=req.getType()){
            List<TaskCaseRunDO> taskCaseRunDOs = taskCaseRunService.getByCaseId(req.getId());
            if(CollectionUtils.isNotEmpty(taskCaseRunDOs)){
                taskCaseRunDOs.stream().forEach(taskCaseRunDO -> {
                    taskCaseRunDO.setCaseType(req.getType());
                    taskCaseRunMapper.update(taskCaseRunDO);
                });
            }
        }

        //判断该接口版本在test_entity中是否存在，不存在，则保存
        ApiDefinition apiDefinition = testEntityService.saveFromApiCenter(caseInfoDO.getEntityType(),caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
        if (StringUtils.isEmpty(originCase.getEntityId())) {
            //之前为空，现在测试对象修改为接口
            if (StringUtils.isNotEmpty(caseInfoDO.getEntityId()) && EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
                //初始化sit环境数据
                caseDataService.initApiDataV2(caseInfoDO.getId(), EnvEnum.SIT.name(), caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion(),apiDefinition);
                //初始化sit环境 task_case_run记录
                taskCaseRunService.addDefaultDataForAllTask(caseInfoDO.getId(), caseInfoDO.getType(), EnvEnum.SIT.name());
            }
            //之前为空，现在测试对象修改为web
            if (StringUtils.isNotEmpty(caseInfoDO.getEntityId()) && EntityTypeEnum.getWebTypeCode().contains(caseInfoDO.getEntityType())) {
                //初始化步骤和片段的启用状态
                caseDataWebService.initWebCaseData(caseInfoDO.getId(),caseInfoDO.getEntityId());
            }
        } else {
            //修改为另一个接口
            if (EntityTypeEnum.API.getCode().equals(originCase.getEntityType())
                    && StringUtils.isNotEmpty(caseInfoDO.getEntityId())
                    && !originCase.getEntityId().equals(caseInfoDO.getEntityId())
                    && StringUtils.isNotEmpty(caseInfoDO.getEntityVersion())) {
                //1.清除case_data，只清除来源为接口的caseData
                caseDataService.deleteByCaseId(caseInfoDO.getId(), null, CaseDataSourceEnum.API);
                //2.清除断言和传值数据
                caseDataAssertService.deleteByCaseId(caseInfoDO.getId(), null, null);
                //3.初始化新接口数据
                caseDataService.initApiDataV2(caseInfoDO.getId(), EnvEnum.SIT.name(), caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion(),apiDefinition);
            }
            //修改为另一个web接口
            if(EntityTypeEnum.getWebTypeCode().contains(originCase.getEntityType())
                    && StringUtils.isNotEmpty(caseInfoDO.getEntityId())
                    && !originCase.getEntityId().equals(caseInfoDO.getEntityId())){
                //1、清除数据清除case_data
                caseDataService.deleteByCaseId(caseInfoDO.getId(), null, CaseDataSourceEnum.API);
                //2、初始化步骤和片段的启用状态
                caseDataWebService.initWebCaseData(caseInfoDO.getId(),caseInfoDO.getEntityId());
            }
        }
        //修改流程用例信息（nature、purpose、priority、scopeId、scopeName、owner），同步更新其中的子用例信息
        this.updateSubCaseBaseInfo(originCase.getId());
        this.handleEntryParam(originCase, req);
        hTestOneComp.updateCaseInfo(caseInfoDO);
    }

    /** 修改流程用例信息（nature、purpose、priority、scopeId、scopeName、owner），同步更新子用例这些字段 */
    private void updateSubCaseBaseInfo(Long flowCaseId) {
        CaseInfoDO flowCase = caseInfoMapper.getById(flowCaseId);
        if (!CaseTypeEnum.FLOW.getCode().equals(flowCase.getType())) {
            return;
        }
        List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseId(flowCaseId);
        if (CollectionUtils.isEmpty(flowSubCases)) {
            return;
        }
        flowSubCases.forEach(flowSubCase -> {
            CaseInfoDO subCase = new CaseInfoDO();
            subCase.setId(flowSubCase.getSubCaseId());
            setSubCaseFields(flowCase, subCase);
            caseInfoMapper.update(subCase);
        });
    }

    /** 获取流程用例下的所有子用例
     * @param req 流程用例ID
     * */
    public PageInfo<CaseDetailVO> getSubCaseList(QuerySubCaseListReq req) {

        String taskApiVersion;
        String taskApiId=null;
        if(req.getTaskId()!=null){
            TaskInfoDTO taskInfo = hTestOneComp.getTaskInfo(req.getTaskId());
            if(taskInfo==null){
                throw new HTestAutoException("任务不存在！");
            }
            if(TaskTypeEnum.REGRESSION_CHANGED.name().equalsIgnoreCase(taskInfo.getType())){
                String tags = taskInfo.getTags();
                if(StringUtils.isNotBlank(taskInfo.getTags())){
                    String[] info = tags.split("_");
                    if(info.length==2){
                        taskApiId= info[0];
                        taskApiVersion = info[1];
                    }
                }
            }
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseInfoSortDO> subCaseList = caseInfoMapper.getSubCaseSort(req.getId());
        PageInfo<CaseInfoSortDO> pageInfo = CommonRespUtils.buildPageResult(subCaseList);

        PageInfo<CaseDetailVO> finalResult = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, finalResult);

        List<CaseDetailVO> result = new ArrayList<>(16);
        String finalTaskApiId = taskApiId;
        subCaseList.forEach(subCase -> {
            CaseDetailVO caseDetailVO = new CaseDetailVO();
            BeanUtils.copyProperties(subCase, caseDetailVO);
            caseDetailVO.setId(subCase.getId());
            caseDetailVO.setEntityName(this.getCaseEntityName(subCase));

            //只要entityId不是本次任务，要维护的接口一律为已维护
            if(StringUtils.isNotEmpty(finalTaskApiId)&&!finalTaskApiId.equals(subCase.getEntityId())){
                caseDetailVO.setStatus(null);
                caseDetailVO.setMark(0);
            }
            //如果是本次任务要维护的接口，则标记一下，同时，状态不做处理-为子用例原本状态
            if(StringUtils.isNotEmpty(finalTaskApiId)&&finalTaskApiId.equals(subCase.getEntityId())){
                caseDetailVO.setMark(1);
            }
            result.add(caseDetailVO);
        });
        finalResult.setList(result);
        return finalResult;
    }

    /** 流程用例下追增子用例
     * 子用例的nature、purpose、priority、scopeId、scopeName、owner 继承自流程用例
     * */
    @Transactional(rollbackFor = Exception.class)
    public Long addSubCase(Long caseId, AddSubCaseReq req) {
        CaseInfoDO flowCase = caseInfoMapper.getById(caseId);
        CaseInfoDO subCase = new CaseInfoDO();
        BeanUtils.copyProperties(req, subCase);
        subCase.setType(CaseTypeEnum.SUB.getCode());
        setSubCaseFields(flowCase, subCase);
        subCase.setStatus(CaseStatusEnum.INIT.getCode());
        subCase.setCreatedBy(ParameterThreadLocal.getName());
        subCase.setUpdatedBy(ParameterThreadLocal.getName());
        caseInfoMapper.add(subCase);
        Long newCaseId = subCase.getId();
        //保存流程用例和子用例的关联
        flowSubCaseService.appendSubCase(caseId, newCaseId);
        //todo 若流程用例原状态为【已维护】，则流程用例状态更新为【待维护】，同步更新HTestOne对应用例状态为【Prepare】
        if(CaseStatusEnum.DONE.getCode().equals(flowCase.getStatus())){
            flowCase.setStatus(CaseStatusEnum.NOT_READY.getCode());
            flowCase.setUpdatedBy(ParameterThreadLocal.getName());
            caseInfoMapper.update(flowCase);
            //同步更新htestOne状态为-Prepare
            hTestOneComp.updateCaseInfo(flowCase);
        }

        //初始化sit环境数据
        if (EntityTypeEnum.API.getCode().equals(req.getEntityType())) {
            ApiDefinition apiDefinition = testEntityService.saveFromApiCenter(req.getEntityType(),req.getEntityId(), req.getEntityVersion());
            caseDataService.initApiDataV2(newCaseId, EnvEnum.SIT.name(), req.getEntityId(), req.getEntityVersion(),apiDefinition);
        }
        if(EntityTypeEnum.getWebTypeCode().contains(req.getEntityType())){
            caseDataWebService.initWebCaseData(newCaseId,req.getEntityId());
        }
        //初始化sit环境 task_case_run记录，初始化的是流程用例
        taskCaseRunService.addDefaultDataForAllTask(caseId, CaseTypeEnum.FLOW.getCode(), EnvEnum.SIT.name());

        return newCaseId;
    }

    /** 流程用例下删除子用例
     * @param caseId 流程用例ID
     * @param subCaseIds 子用例ID集合
     * */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubCase(Long caseId, List<Long> subCaseIds) {
        if (caseId == null || CollectionUtils.isEmpty(subCaseIds)) {
            return;
        }
        //1.删除关系
        flowSubCaseService.deleteSubCase(caseId, subCaseIds);
        //2.删除用例基本信息
        caseInfoMapper.deleteByIds(subCaseIds);
        subCaseIds.forEach(subCaseId -> {
            //3.删除用例数据
            caseDataService.deleteByCaseId(subCaseId, EnvEnum.SIT, null);
            //4.删除前后置动作
            caseDataActionService.deleteByCaseId(subCaseId);
            //5.删除传值及检查点
            caseDataAssertService.deleteByCaseId(subCaseId, EnvEnum.SIT.name(), null);
        });

        //todo 若流程用例原状态为【已维护】且已无其他剩余子用例，则更新流程用例状态为【初始化】，同步更新HTestOne对应用例状态为【Prepare】
        //todo 若流程用例原状态为【待维护】且剩余子用例状态全部为【已维护】，则更新流程用例状态为【已维护】，同步更新HTestOne对应用例状态为【Pass】；
        //3.1 查找当前用例的其他所有子用例
        List<FlowSubCase> otherSubCases = flowSubCaseService.getSubCaseExceptCurSubByCaseId(caseId, subCaseIds);
        //3.2 查询流程用例信息
        CaseInfoDO caseInfo = caseInfoMapper.getById(caseId);
        //3.3 若流程用例原状态为【已维护】且已无其他剩余子用例，则更新流程用例状态为【初始化】
        if(CollectionUtils.isEmpty(otherSubCases)){
            if(CaseStatusEnum.DONE.getCode().equals(caseInfo.getStatus())){
                caseInfo.setStatus(CaseStatusEnum.INIT.getCode());
                caseInfo.setUpdatedBy(ParameterThreadLocal.getName());
                caseInfoMapper.update(caseInfo);
                //同步更新HTestOne对应用例状态为【Prepare】
                hTestOneComp.updateCaseInfo(caseInfo);
                return;
            }
            return;
        }

        //
        List<Long> otherSubCaseIds = otherSubCases.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList());
        List<CaseInfoDO> subCaseInfos = caseInfoMapper.getByIds(otherSubCaseIds);
        //找到一个不是已维护或者废弃的用例
        CaseInfoDO caseInfoDO = subCaseInfos.stream()
                .filter(sub -> {
                    if (!CaseStatusEnum.DONE.getCode().equals(sub.getStatus()) && !CaseStatusEnum.DISCARD.getCode().equals(sub.getStatus())) {
                        return true;
                    }
                    return false;
                }).findFirst().orElse(null);

        //3.4 若流程用例原状态为【待维护】且剩余子用例状态全部为【已维护】，则更新流程用例状态为【已维护】
        if(CaseStatusEnum.NOT_READY.getCode().equals(caseInfo.getStatus()) && caseInfoDO==null){
            caseInfo.setStatus(CaseStatusEnum.DONE.getCode());
            caseInfo.setUpdatedBy(ParameterThreadLocal.getName());

            // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
            if (caseInfo.getDoneAt() == null) {
                caseInfo.setDoneAt(java.time.LocalDateTime.now());
            }

            caseInfoMapper.update(caseInfo);
            //同步更新HTestOne对应用例状态为【Pass】
            hTestOneComp.updateCaseInfo(caseInfo);
        }
    }

    private void setSubCaseFields(CaseInfoDO flowCase, CaseInfoDO subCase) {
        subCase.setNature(flowCase.getNature());
        subCase.setPurpose(flowCase.getPurpose());
        subCase.setPriority(flowCase.getPriority());
        subCase.setScopeId(flowCase.getScopeId());
        subCase.setScopeName(flowCase.getScopeName());
        subCase.setOwner(flowCase.getOwner());
        subCase.setOrg(flowCase.getOrg());
        subCase.setUpdatedBy(ParameterThreadLocal.getName());

    }

    /** 流程用例下的子用例重新排序
     * @param caseId 流程用例ID
     * @param subCaseIds 子用例ID
     * */
    public void sortSubCase(Long caseId, List<Long> subCaseIds) {
        flowSubCaseService.updateSort(caseId, subCaseIds);
    }

    /** 获取entity名称
     * 接口：{接口url}-{接口名称}
     * 数据源: {数据源名称}
     * */
    private String getCaseEntityName(CaseInfoDO caseInfoDO) {
        if (EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            TestEntity testEntity = testEntityService.getBaseColumn(TestEntityTypeEnum.API, caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
            if(testEntity == null){
                return null;
            }
            return testEntity.getPath() + "-" + testEntity.getName();
        } else if (EntityTypeEnum.getWebTypeCode().contains(caseInfoDO.getEntityType())) {
            //TestEntity testEntity = testEntityService.getBaseColumn(TestEntityTypeEnum.WEB, caseInfoDO.getEntityId(), null);
            TestEntity testEntity = testEntityService.getBaseColumn(caseInfoDO.getEntityType(),caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
            if(testEntity == null){
                return null;
            }
            return testEntity.getName();

        } else {
            return caseInfoDO.getName();
        }
    }

    /** 请求入口有修改，处理其中的参数化参数
     * 1.请求入口中的参数化的参数，需要刷到case_data中
     * 2.请求入口中的参数数据需要重置
     * */
    public void handleEntryParam(CaseInfoDO originCase, EditCaseInfoReq req) {
        Long oldEntryId = originCase.getEntryId();
        Long newEntryId = req.getEntryId();
        if (oldEntryId == null && newEntryId == null) {
            return;
        }
        if (oldEntryId == null) {
            //请求入口中可参数化的参数，并且参数值不为空，刷到case_data中
            this.addEntryParamToCaseData(originCase.getId(), EnvEnum.SIT.name(), newEntryId);
        }
        if (oldEntryId != null && newEntryId != null && !oldEntryId.equals(newEntryId)) {
            //修改请求入口，清除case_data中原来的入口中的参数化数据。再新增新的参数化数据
            caseDataService.deleteByCaseIdAndType(originCase.getId(), EnvEnum.SIT.name(), CaseDataSourceEnum.ENTRY);
            this.addEntryParamToCaseData(originCase.getId(), EnvEnum.SIT.name(), newEntryId);
        }
    }

    /** 入口中，可参数化的参数，当value不为空，刷到case_data中。根据env找到对应的value */
    private void addEntryParamToCaseData(Long caseId, String env, Long entryId) {
        List<EntryInfoParam> paramList = entryInfoParamService.getReqParameterizedList(entryId);
        if (CollectionUtils.isEmpty(paramList)) {
            return;
        }
        paramList.forEach(entryInfoParam -> {
            if (StringUtils.isNotEmpty(entryInfoParam.getValue())) {
                caseDataService.save(entryInfoParamService.buildCaseData(caseId, env, entryInfoParam));
            }
        });
    }

    /**
     * 单用例，直接返回用例基本信息；流程用例，返回用例下的子用例
     * @param req 分页参数,ID
     * @return 单用例及子用例列表
     */
    public PageInfo<CaseDetailVO> getSingleAndSubCaseList(QuerySubCaseListReq req) {
        CaseInfoDO caseInfoDO = caseInfoMapper.getById(req.getId());
        if (Objects.isNull(caseInfoDO)) {
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
        if (CaseTypeEnum.FLOW.getCode().equals(caseInfoDO.getType())) {
            return getSubCaseList(req);
        } else {
            PageInfo<CaseInfoDO> pageInfo = CommonRespUtils.buildPageResult(ImmutableList.of(caseInfoDO));
            PageInfo<CaseDetailVO> finalResult = new PageInfo<>();
            BeanUtils.copyProperties(pageInfo, finalResult);
            List<CaseDetailVO> result = new ArrayList<>(16);
            CaseDetailVO caseDetailVO = new CaseDetailVO();
            BeanUtils.copyProperties(caseInfoDO, caseDetailVO);
            caseDetailVO.setId(caseInfoDO.getId());
            caseDetailVO.setEntityName(this.getCaseEntityName(caseInfoDO));
            result.add(caseDetailVO);
            finalResult.setList(result);
          return finalResult;
        }
    }

    /**
     * 复制单用例或流程子用例到流程用例下
     */
    @Transactional(rollbackFor = Exception.class)
    public void copySingleAndSubCase(FlowSubCaseSortReq req) {
        if (CollectionUtils.isEmpty(req.getSubCaseIds())) {
            throw new HTestAutoException("复制的用例ID不能为空！");
        }
        // 1、查出用例基本信息，并创建
        List<Long> newCaseIds = new ArrayList<>(10);

        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.getByIds(req.getSubCaseIds());
        caseInfoDOList.forEach(caseInfoDO -> {
            CaseInfoDO newCaseInfo = new CaseInfoDO();
            BeanUtils.copyProperties(caseInfoDO, newCaseInfo);
            newCaseInfo.setId(null);
            newCaseInfo.setType(CaseTypeEnum.SUB.getCode());
            newCaseInfo.setStatus(CaseStatusEnum.INIT.getCode());
            newCaseInfo.setCreatedBy(ParameterThreadLocal.getName());
            newCaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
            newCaseInfo.setCreatedAt(null);
            newCaseInfo.setUpdatedAt(null);
            caseInfoMapper.add(newCaseInfo);
            newCaseIds.add(newCaseInfo.getId());
            copyCaseData(caseInfoDO.getId(), newCaseInfo.getId(), newCaseInfo.getEnv());
            copyCaseDataAction(caseInfoDO.getId(), newCaseInfo.getId(), newCaseInfo.getEnv());
            copyCaseDataAssert(caseInfoDO.getId(), newCaseInfo.getId(), newCaseInfo.getEnv());
        });

        newCaseIds.forEach(caseId -> {
            // 2、将新创建的子用例绑定到流程用例上
            flowSubCaseService.appendSubCase(req.getId(), caseId);
        });
    }

    /**
     * 复制断言数据
     * @param oldCaseId 被复制的用例ID
     * @param newCaseId 新用例的ID
     * @param env 环境
     */
    private void copyCaseDataAssert(Long oldCaseId, Long newCaseId, String env) {
        List<CaseDataAssert> caseDataAssertList = caseDataAssertService.getByCaseId(oldCaseId, env, null);
        if (CollectionUtils.isNotEmpty(caseDataAssertList)) {
            caseDataAssertList.forEach(caseDataAssert -> {
                CaseDataAssert newCaseDataAssert = new CaseDataAssert();
                BeanUtils.copyProperties(caseDataAssert, newCaseDataAssert);
                newCaseDataAssert.setCaseId(newCaseId);
                newCaseDataAssert.setId(null);
                newCaseDataAssert.setCreatedAt(null);
                newCaseDataAssert.setUpdatedAt(null);
                caseDataAssertService.add(newCaseDataAssert);
            });
        }
    }

    /**
     * 复制前后置动作数据
     * @param oldCaseId 被复制的用例ID
     * @param newCaseId 新用例的ID
     * @param env 环境
     */
    public void copyCaseDataAction(Long oldCaseId, Long newCaseId, String env) {
        List<CaseDataAction> caseDataActionList = caseDataActionService.getByCaseId(oldCaseId, null, env);
        if (CollectionUtils.isNotEmpty(caseDataActionList)) {
            caseDataActionList.forEach(caseDataAction -> {
                CaseDataAction newCaseDateAction = new CaseDataAction();
                BeanUtils.copyProperties(caseDataAction, newCaseDateAction);
                newCaseDateAction.setCaseId(newCaseId);
                newCaseDateAction.setId(null);
                newCaseDateAction.setCreatedAt(null);
                newCaseDateAction.setUpdatedAt(null);
                caseDataActionService.add(newCaseDateAction);
            });
        }
    }

    /**
     * 复制请求数据
     * @param oldCaseId 被复制的用例ID
     * @param newCaseId 新用例的ID
     * @param env 环境
     */
    public void copyCaseData(Long oldCaseId, Long newCaseId, String env) {
        List<CaseData> caseDataList = caseDataService.getByCaseId(oldCaseId, env);
        if (CollectionUtils.isNotEmpty(caseDataList)) {
            caseDataList.forEach(caseData -> {
                CaseData newCaseDate = new CaseData();
                BeanUtils.copyProperties(caseData, newCaseDate);
                newCaseDate.setCaseId(newCaseId);
                newCaseDate.setId(null);
                newCaseDate.setCreatedAt(null);
                newCaseDate.setUpdatedAt(null);
                caseDataService.save(newCaseDate);
            });
        }
    }

    /**
     *
     *  1）变更测试任务：新增任务与用例的关联状态（待维护、已维护），【批量维护完成状态】按钮实现功能为将勾选的单用例及流程用例的关联状态更新为“已维护”，
     * 更新前需要校验勾选的单用例与流程子用例的所属接口版本是否已更新为当前变更测试任务的接口版本，若是则更新关联状态为“已维护”，若否则不予更新同时给予用户提示信息；
     * 另外，在更新流程子用例状态的同时，自动判断是否同步更新流程用例状态为“已维护"（当全部子用例均为已维护时，更新流程用例状态为"已维护")；
     * （2）变更测试任务：新增【批量维护接口版本】按钮，用于批量更新勾选的且当前变更接口涉及的全部单用例、流程用例所属子用例的接口版本；
     * （3）由于以上新增了任务与用例的关联状态，故原有其他任务在操作【批量维护完成状态】按钮功能在现有批量更新单用例、流程用例及其子用例状态为“已维护”的同时，
     * 也同步更新本关联状态为“已维护”
     * @param req
     */
    public void batchUpdateCaseInfo(BatchEditCaseInfoReq req) {
        if (CollectionUtils.isEmpty(req.getIds())) {
            throw new HTestAutoException("请选择用例！");
        }
        // 0、查询任务信息
        TaskInfoDTO taskInfo = hTestOneComp.getTaskInfo(req.getTaskId());
        if (taskInfo == null) {
            throw new HTestAutoException("任务不存在！");
        }

        if(TaskTypeEnum.REGRESSION_CHANGED.name().equalsIgnoreCase(taskInfo.getType())){
           batchUpdateApiChangeTaskCaseStatus(req,taskInfo);
           return;
        }

        // 1、用例基本信息
        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.getByIds(req.getIds());
        // 2、取出单用例
        List<CaseInfoDO> singleCases = caseInfoDOList.stream().filter(caseInfoDO -> CaseTypeEnum.SINGLE.getCode().equals(caseInfoDO.getType())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(singleCases)) {
            singleCases.forEach(singleCase -> {

                if (TestEntityTypeEnum.API.getCode().equals(singleCase.getEntityType())) {
                    // 2.1、检查单用例的断言
                    List<CaseDataAssert> caseDataAssertList = caseDataAssertService.getByCaseId(singleCase.getId(), EnvEnum.SIT.name(), null);
                    if (CollectionUtils.isEmpty(caseDataAssertList)) {
                        throw new HTestAutoException("单用例未设置断言，请先设置断言！单用例ID为：CASE-" + singleCase.getId());
                    }
                } else {
                    checkEntityCaseAssert(null, singleCase);
                }

                // 2.2、检查单用例执行状态是否为成功
                TaskCaseRunDO taskCaseRunDO = taskCaseRunService.getByTaskIdAndCaseId(req.getTaskId(), singleCase.getId(), EnvEnum.SIT.name());
                if (taskCaseRunDO != null && !RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())) {
                    if (RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus()) && taskCaseRunDO.getFailType() != null) {
                        log.info("用例执行失败，但是失败原因不为空，所以不需要校验。id={}, caseId={}", taskCaseRunDO.getId(), taskCaseRunDO.getCaseId());
                    } else {
                        throw new HTestAutoException("编辑失败，存在未执行成功或执行失败且未分析失败原因的用例！单用例ID为：CASE-" + singleCase.getId());
                    }
                }
            });
        }
        // 3、 取出流程用例
        List<Long> flowCaseIds = caseInfoDOList.stream().filter(caseInfoDO -> CaseTypeEnum.FLOW.getCode().equals(caseInfoDO.getType())).map(CaseInfoDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(flowCaseIds)) {
            // 3.1、找出流程用例下的子用例
            List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseIds(flowCaseIds);
            if (CollectionUtils.isEmpty(flowSubCases)) {
                throw new HTestAutoException("流程用例未设置子用例，请先添加子用例！流程用例ID为：CASE-" + flowCaseIds);
            }
            if (CollectionUtils.isNotEmpty(flowSubCases)) {
                flowSubCases.forEach(flowSubCase -> {
                    CaseInfoDO subCase = caseInfoMapper.getById(flowSubCase.getSubCaseId());
                    if (Objects.nonNull(subCase)) {
                        if (TestEntityTypeEnum.API.getCode().equals(subCase.getEntityType())) {
                            // 3.1.1、检查子用例的断言
                            List<CaseDataAssert> caseDataAssertList = caseDataAssertService.getByCaseId(flowSubCase.getSubCaseId(), EnvEnum.SIT.name(), null);
                            if (CollectionUtils.isEmpty(caseDataAssertList)) {
                                throw new HTestAutoException("流程用例【CASE-" + flowSubCase.getCaseId() + "】所属子用例【CASE-" + flowSubCase.getSubCaseId() + "】未设置断言！");
                            }
                        } else {
                            // 模板用例，断言步骤中是否有断言，并且是启用的
                            checkEntityCaseAssert(flowSubCase.getCaseId(), subCase);
                        }
                    }
                });
            }
            // 3.2、 检查流程用例执行状态
            flowCaseIds.forEach(flowCaseId -> {
                // 3.2.1、检查流程用例执行状态是否为成功
                TaskCaseRunDO taskCaseRunDO = taskCaseRunService.getByTaskIdAndCaseId(req.getTaskId(), flowCaseId, EnvEnum.SIT.name());
                if (taskCaseRunDO != null && !RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())) {
                    if (RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus()) && taskCaseRunDO.getFailType() != null) {
                        log.info("用例执行失败，但是失败原因不为空，所以不需要校验。id={}, caseId={}", taskCaseRunDO.getId(), taskCaseRunDO.getCaseId());
                    } else {
                        throw new HTestAutoException("编辑失败，存在未执行成功或执行失败且未分析失败原因的用例！流程用例ID为：CASE-" + flowCaseId);
                    }
                }
            });

            //3.3 更新自动化平台流程子用例状态
            flowSubCases.forEach(subCase -> {
                if (CommonSwitchEnum.YES.getCode().equals(req.getUpdateSwitch())) {
                    CaseInfoDO subCaseInfo = new CaseInfoDO();
                    subCaseInfo.setId(subCase.getSubCaseId());
                    subCaseInfo.setStatus(req.getStatus());
                    subCaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
                    subCaseInfo.setUpdatedAt(null);

                    // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
                    CaseInfoDO currentSubCase = caseInfoMapper.getById(subCase.getSubCaseId());
                    if (CaseStatusEnum.DONE.getCode().equals(req.getStatus()) && currentSubCase.getDoneAt() == null) {
                        subCaseInfo.setDoneAt(java.time.LocalDateTime.now());
                    }

                    //更新自动化平台流程子用例状态
                    caseInfoMapper.update(subCaseInfo);
                }
            });
        }
        if (CommonSwitchEnum.YES.getCode().equals(req.getUpdateSwitch())) {
            // 4、更新用例状态
            caseInfoDOList.forEach(caseInfoDO -> {
                CaseInfoDO caseInfo = new CaseInfoDO();
                BeanUtils.copyProperties(caseInfoDO, caseInfo);
                caseInfo.setStatus(req.getStatus());
                caseInfo.setUpdatedBy(ParameterThreadLocal.getName());
                caseInfo.setUpdatedAt(null);

                // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
                if (CaseStatusEnum.DONE.getCode().equals(req.getStatus()) && caseInfoDO.getDoneAt() == null) {
                    caseInfo.setDoneAt(java.time.LocalDateTime.now());
                }

                // 4.1 更新自动化平台用例状态
                caseInfoMapper.update(caseInfo);
                // 4.2、更新测试一站式用例状态
                hTestOneComp.updateCaseInfo(caseInfo);
                // 4.3、更新自动化平台，任务与用例的的关联状态
                TaskCaseDO taskCaseDO = taskCaseService.getByTaskIdAndCaseId(req.getTaskId(), caseInfoDO.getId());
                if(taskCaseDO != null){
                    taskCaseDO.setStatus(req.getStatus());
                    taskCaseDO.setUpdatedBy(ParameterThreadLocal.getName());
                    taskCaseDO.setUpdatedAt(null);
                    taskCaseService.update(taskCaseDO);
                }
            });
        }
    }

    private void checkEntityCaseAssert(Long flowCaseId, CaseInfoDO subCase) {
        boolean isAssert = false;
        CommonResp<TestEntityContentVO> commonResp = caseApiDataFeignClient.getWebCaseData(subCase.getId(), subCase.getEnv(), 0);
        if (commonResp.getData() != null) {
            TestEntityContentVO entityContent = commonResp.getData();
            if (CollectionUtils.isNotEmpty(entityContent.getTestSectionVOList())) {
                for (TestSectionContentVO sectionContent : entityContent.getTestSectionVOList()) {
                    // 模板中片段启用，用例中片段启用
                    if (sectionContent.getStatus() == 1 && "ON".equals(sectionContent.getCaseStatus())) {
                        if (CollectionUtils.isNotEmpty(sectionContent.getChildren())) {
                            for (SectionStepContentVO stepContent : sectionContent.getChildren()) {
                                // 模板中步骤启用, 用例中片段启用
                                if (stepContent.getStatus() == 1 && "ON".equals(stepContent.getCaseStatus()) && StepAssertTypeEnum.STEP_CHECK.getCode().equals(stepContent.getAssertType())) {
                                    isAssert = true;
                                    break;
                                }
                            }
                        }
                    }
                    if (isAssert) {
                        break;
                    }
                }
            }
        }
        if (!isAssert) {
            throw new HTestAutoException(flowCaseId != null ? "流程用例【CASE-" + flowCaseId + "】所属子用例【CASE-" + subCase.getId() + "】未设置断言！" : "单用例【CASE-" + subCase.getId() + "】未设置断言！");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateApiChangeTaskCaseStatus(BatchEditCaseInfoReq req,TaskInfoDTO taskInfo) {

        //当tag不是apiId_version格式，则不处理,并给出提示
        String tags = taskInfo.getTags();
        if(StringUtils.isBlank(tags)){
            throw new HTestAutoException("变更测试任务的接口版本未知！");
        }
        String[] info = tags.split("_");
        if(info.length<2){
            throw new HTestAutoException("变更测试任务的接口版本未知！");
        }

        String taskApiId= info[0];
        String taskApiVersion = info[1];

        if(StringUtils.isBlank(taskApiId)||StringUtils.isBlank(taskApiVersion)){
            log.error("变更测试任务的接口信息={},{}",taskApiId,taskApiVersion);
            throw new HTestAutoException("变更测试任务的接口或者接口版本信息缺失！");
        }

        //变更任务要考虑，所属接口版本是否已更新为当前变更测试任务的接口版本，若是则更新关联状态为“已维护”，若否则不予更新同时给予用户提示信息；
        req.setUpdateSwitch(1);

        //需要判断接口是否存在,存在为true,不存在为false
        boolean flag=false;
        try{
            ApiDocInfo apiDetail = apiCenterService.getApiDetail(taskApiId, taskApiVersion);
            if(apiDetail!=null){
                flag=true;
            }else {
                log.warn("apiId:{},{} Is Null", taskApiId,taskApiVersion);
            }

        }catch (Exception e){
            log.warn("apiId:{},{} not found;Exception:{}", taskApiId,taskApiVersion,e);
        }
        // 1、用例基本信息
        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.getByIds(req.getIds());
        // 2、取出单用例
        List<CaseInfoDO> singleCases = caseInfoDOList.stream().filter(caseInfoDO -> CaseTypeEnum.SINGLE.getCode().equals(caseInfoDO.getType())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(singleCases)) {
            // lambda 表达式中使用的变量应为 final 或有效 final
            boolean finalFlag = flag;
            singleCases.forEach(singleCase -> {

                if (TestEntityTypeEnum.API.getCode().equals(singleCase.getEntityType())) {
                    // 2.1、检查单用例的断言
                    List<CaseDataAssert> caseDataAssertList = caseDataAssertService.getByCaseId(singleCase.getId(), EnvEnum.SIT.name(), null);
                    if (CollectionUtils.isEmpty(caseDataAssertList)) {
                        throw new HTestAutoException("单用例未设置断言，请先设置断言！单用例ID为：CASE-" + singleCase.getId());
                    }
                }else{
                    checkEntityCaseAssert(null, singleCase);
                }

                // 2.2、检查单用例执行状态是否为成功
                TaskCaseRunDO taskCaseRunDO = taskCaseRunService.getByTaskIdAndCaseId(req.getTaskId(), singleCase.getId(), EnvEnum.SIT.name());
                if (taskCaseRunDO != null && !RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())) {
                    if (RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus()) && taskCaseRunDO.getFailType() != null) {
                        log.info("用例执行失败，但是失败原因不为空，所以不需要校验。id={}, caseId={}", taskCaseRunDO.getId(), taskCaseRunDO.getCaseId());
                    } else {
                        throw new HTestAutoException("编辑失败，请先将该用例执行成功！单用例ID为：CASE-" + singleCase.getId());
                    }
                }
                if (CommonSwitchEnum.YES.getCode().equals(req.getUpdateSwitch())) {
                    CaseInfoDO singleCaseInfo = new CaseInfoDO();
                    BeanUtils.copyProperties(singleCase, singleCaseInfo);
                    singleCaseInfo.setStatus(req.getStatus());
                    singleCaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
                    singleCaseInfo.setUpdatedAt(null);

                    // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
                    if (CaseStatusEnum.DONE.getCode().equals(req.getStatus()) && singleCase.getDoneAt() == null) {
                        singleCaseInfo.setDoneAt(java.time.LocalDateTime.now());
                    }

                    // 2.3 更新自动化平台单用例状态
                    //1）生产数据库存在部分数据没有entityId字段，-注意空指针异常
                    if(taskApiId.equals(singleCase.getEntityId())){

                        //2）生产数据库存在部分数据没有entityVersion字段，且web用例的entityVersion为空--注意空指针异常
                        if(StringUtils.isNotBlank(singleCase.getEntityVersion())){

                            //3）单用例的所属接口版本是否已更新为当前变更测试任务的接口版本; 大于等于当前任务版本时，可以处理
                            if(compareVersion(singleCase.getEntityVersion(), taskApiVersion)){
                                // 1 更新自动化平台用例状态
                                caseInfoMapper.update(singleCaseInfo);
                                // 2、更新测试一站式用例状态
                                hTestOneComp.updateCaseInfo(singleCaseInfo);
                                // 3、更新自动化平台，任务与用例的的关联状态
                                TaskCaseDO taskCaseDO = taskCaseService.getByTaskIdAndCaseId(req.getTaskId(), singleCase.getId());
                                if(taskCaseDO != null){
                                    taskCaseDO.setStatus(req.getStatus());
                                    taskCaseDO.setUpdatedBy(ParameterThreadLocal.getName());
                                    taskCaseDO.setUpdatedAt(null);
                                    taskCaseService.update(taskCaseDO);
                                }

                            } else {
                                //todo 判断变更API版本是否存在，不存在则处理变更任务，存在则抛出问题
                                if(finalFlag){
                                    //变更测试任务的接口版本存在，抛出问题
                                    throw new HTestAutoException("编辑失败，请先将该单用例接口版本更新为当前变更测试任务的接口版本！单用例ID为：CASE-"
                                            + singleCase.getId());
                                }
                                // 1 更新自动化平台用例状态
                                caseInfoMapper.update(singleCaseInfo);
                                // 2、更新测试一站式用例状态
                                hTestOneComp.updateCaseInfo(singleCaseInfo);
                                // 3、更新自动化平台，任务与用例的的关联状态
                                TaskCaseDO taskCaseDO = taskCaseService.getByTaskIdAndCaseId(req.getTaskId(), singleCase.getId());
                                if(taskCaseDO != null){
                                    taskCaseDO.setStatus(req.getStatus());
                                    taskCaseDO.setUpdatedBy(ParameterThreadLocal.getName());
                                    taskCaseDO.setUpdatedAt(null);
                                    taskCaseService.update(taskCaseDO);
                                }

                            }
                        }
                    }
                }
            });
        }
        // 3、 取出流程用例
        List<Long> flowCaseIds = caseInfoDOList.stream().filter(caseInfoDO -> CaseTypeEnum.FLOW.getCode().equals(caseInfoDO.getType())).map(CaseInfoDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(flowCaseIds)) {
            // 3.1、找出流程用例下的子用例
            List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseIds(flowCaseIds);
            if (CollectionUtils.isEmpty(flowSubCases)) {
                throw new HTestAutoException("流程用例未设置子用例，请先添加子用例！流程用例ID为：CASE-" + flowCaseIds);
            }
            if (CollectionUtils.isNotEmpty(flowSubCases)) {
                flowSubCases.forEach(flowSubCase -> {
                    CaseInfoDO subCase = caseInfoMapper.getById(flowSubCase.getSubCaseId());
                    if (Objects.nonNull(subCase)) {
                        if (TestEntityTypeEnum.API.getCode().equals(subCase.getEntityType())) {
                            // 3.1.1、检查子用例的断言
                            List<CaseDataAssert> caseDataAssertList = caseDataAssertService.getByCaseId(flowSubCase.getSubCaseId(), EnvEnum.SIT.name(), null);
                            if (CollectionUtils.isEmpty(caseDataAssertList)) {
                                throw new HTestAutoException("流程用例下存在子用例未设置断言，请先设置断言！流程用例ID为：CASE-" + flowSubCase.getCaseId()
                                        + "，子用例ID为：CASE-" + flowSubCase.getSubCaseId());
                            }
                        }else{
                            // 模板用例，断言步骤中是否有断言，并且是启用的
                            checkEntityCaseAssert(flowSubCase.getCaseId(), subCase);
                        }
                    }

                });
            }
            // 3.2、 检查流程用例执行状态
            flowCaseIds.forEach(flowCaseId -> {
                // 3.2.1、检查流程用例执行状态是否为成功
                TaskCaseRunDO taskCaseRunDO = taskCaseRunService.getByTaskIdAndCaseId(req.getTaskId(), flowCaseId, EnvEnum.SIT.name());
                if (taskCaseRunDO != null && !RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())) {

                    if (RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus()) && taskCaseRunDO.getFailType() != null) {
                        log.info("用例执行失败，但是失败原因不为空，所以不需要校验。id={}, caseId={}", taskCaseRunDO.getId(), taskCaseRunDO.getCaseId());
                    } else {
                        throw new HTestAutoException("编辑失败，存在未执行成功或执行失败且未分析失败原因的用例，请先将该用例执行成功！流程用例ID为：CASE-" + flowCaseId);
                    }
                }
            });

            //3.3 更新自动化平台流程子用例状态
            for (FlowSubCase subCase:flowSubCases) {
                if (CommonSwitchEnum.YES.getCode().equals(req.getUpdateSwitch())) {
                    CaseInfoDO subCaseInfo = new CaseInfoDO();
                    subCaseInfo.setId(subCase.getSubCaseId());
                    subCaseInfo.setStatus(req.getStatus());
                    subCaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
                    subCaseInfo.setUpdatedAt(null);
                    //更新自动化平台流程子用例状态
                    CaseInfoDO caseInfo = caseInfoMapper.getById(subCase.getSubCaseId());
                    // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
                    if (CaseStatusEnum.DONE.getCode().equals(req.getStatus()) && caseInfo.getDoneAt() == null) {
                        subCaseInfo.setDoneAt(java.time.LocalDateTime.now());
                    }
                    //生产数据库存在部分数据没有entityId字段-注意空指针异常
                    //生产数据库存在部分数据没有entityVersion字段，且web用例的entityVersion为空-注意空指针异常
                    //子用例的所属接口是否为变更测试任务的接口，其他接口不做处理
                    if(taskApiId.equals(caseInfo.getEntityId())){
                        //子用例的所属接口版本是否已更新为当前变更测试任务的接口版本; 大于等于当前任务版本时，可以处理
                        if(compareVersion(caseInfo.getEntityVersion(), taskApiVersion)){
                            caseInfoMapper.update(subCaseInfo);
                            //1、判断是否更新【流程用例的关联状态】为“已维护” -当全部变更接口子用例状态为已维护，则更新流程用例关联状态为“已维护"
                            updateTaskCaseStatus(taskApiId,subCase.getCaseId(),req);
                            //2、判断是否同步更新【流程用例状态】为“已维护"-当全部子用例均为已维护时，更新流程用例状态为"已维护"
                            updateFlowCaseStatus(subCase.getCaseId(), req);

                        } else {
                            //todo 判断变更API版本是否存在，不存在则处理变更任务，存在则抛出问题

                            //变更测试任务的接口版本存在，抛出问题
                            if(flag){
                                throw new HTestAutoException("编辑失败，请先将该子用例接口版本更新为当前变更测试任务的接口版本！流程用例ID为：CASE-" +
                                        subCase.getCaseId()+ "，子用例ID为：CASE-" + subCase.getSubCaseId());
                            }

                            //不存在API，则继续翻转任务状态处理
                            caseInfoMapper.update(subCaseInfo);
                            //1、判断是否更新【流程用例的关联状态】为“已维护” -当全部变更接口子用例状态为已维护，则更新流程用例关联状态为“已维护"
                            updateTaskCaseStatus(taskApiId,subCase.getCaseId(),req);
                            //2、判断是否同步更新【流程用例状态】为“已维护"-当全部子用例均为已维护时，更新流程用例状态为"已维护"
                            updateFlowCaseStatus(subCase.getCaseId(), req);


                        }
                    }

                }
            }
        }

    }

    /**
     * V1.0，使用V进行截取， 取1.0 ，然后进行比较
     */
    private static boolean compareVersion(String apiChangeVersion, String taskCaseVersion) {
        if (apiChangeVersion == null || taskCaseVersion == null) return false;
        // 去掉前缀非数字字符，如V
        String s1 = apiChangeVersion.replaceAll("^[^0-9]+", "");
        String s2 = taskCaseVersion.replaceAll("^[^0-9]+", "");
        String[] arr1 = s1.split("\\.");
        String[] arr2 = s2.split("\\.");
        int len = Math.max(arr1.length, arr2.length);
        for (int i = 0; i < len; i++) {
            int num1 = i < arr1.length ? parseIntSafe(arr1[i]) : 0;
            int num2 = i < arr2.length ? parseIntSafe(arr2[i]) : 0;
            if (num1 > num2) return true;
            if (num1 < num2) return false;
        }
        return true;
    }

    /**
     * 安全转换字符串为int，异常时返回0
     */
    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    public void updateTaskCaseStatus( String apiId,Long caseId,BatchEditCaseInfoReq req) {
        List<CaseInfoSortDO> subCaseInfos = caseInfoMapper.getSubCaseSort(caseId);

        CaseInfoSortDO caseInfoSortDO = subCaseInfos.stream()
                .filter(sub -> apiId.equals(sub.getEntityId()))
                .filter(sub -> CaseStatusEnum.NOT_READY.getCode().equals(sub.getStatus()))
                .filter(sub -> CaseStatusEnum.INIT.getCode().equals(sub.getStatus()))
                .findFirst()
                .orElse(null);

        if(caseInfoSortDO == null){
            //更新自动化平台，任务与用例的的关联状态
            TaskCaseDO taskCaseDO = taskCaseService.getByTaskIdAndCaseId(req.getTaskId(), caseId);
            if(taskCaseDO != null){
                taskCaseDO.setStatus(req.getStatus());
                taskCaseDO.setUpdatedBy(ParameterThreadLocal.getName());
                taskCaseDO.setUpdatedAt(null);
                taskCaseService.update(taskCaseDO);
            }
        }


    }

    //在更新流程子用例状态的同时，自动判断是否同步更新流程用例状态为“已维护"（当全部子用例均为已维护时，更新流程用例状态为"已维护")
    public void updateFlowCaseStatus(Long caseId, BatchEditCaseInfoReq req) {
        List<CaseInfoSortDO> subCaseInfos = caseInfoMapper.getSubCaseSort(caseId);
        //查找用例状态不是已维护的
        //查找状态是待维护的
        CaseInfoSortDO caseInfoSortDO = subCaseInfos.stream()
                .filter(sub -> !CaseStatusEnum.DONE.getCode().equals(sub.getStatus()))
                //.filter(sub -> CaseStatusEnum.NOT_READY.getCode().equals(sub.getStatus()))
                .findFirst()
                .orElse(null);

        if(caseInfoSortDO==null){
            // 获取流程用例当前信息，判断是否需要设置首次维护时间
            CaseInfoDO currentFlowCase = caseInfoMapper.getById(caseId);

            CaseInfoDO flowCaseInfo = new CaseInfoDO();
            flowCaseInfo.setId(caseId);
            flowCaseInfo.setStatus(CaseStatusEnum.DONE.getCode());
            flowCaseInfo.setUpdatedBy(ParameterThreadLocal.getName());
            flowCaseInfo.setUpdatedAt(null);

            // 当状态更新为"已维护"且首次维护完成时间为空时，保存首次维护完成时间
            if (currentFlowCase != null && currentFlowCase.getDoneAt() == null) {
                flowCaseInfo.setDoneAt(java.time.LocalDateTime.now());
            }

            // 1 更新自动化平台流程用例状态
            caseInfoMapper.update(flowCaseInfo);
            // 2、更新测试一站式用例状态
            hTestOneComp.updateCaseInfo(flowCaseInfo);
        }

    }

    public void updateTestScopeName(EditTestScope testScope){
        log.info("testScope={}",testScope);
        if(testScope==null||StringUtils.isEmpty(testScope.getScopeId())){
            return;
        }
        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.getByScopeId(testScope.getScopeId());
        if(CollectionUtils.isEmpty(caseInfoDOList)){
            return;
        }
        caseInfoDOList.forEach(caseInfo ->{
            CaseInfoDO updateCase=new CaseInfoDO();
            updateCase.setId(caseInfo.getId());
            //updateCase.setScopeId(caseInfo.getScopeId());
            updateCase.setScopeName(testScope.getScopeName());
            this.update(updateCase);
        });

    }


    public List<CaseInfoDO> getByEntityIdAndVersion(String apiId,String version,Integer status){
        return caseInfoMapper.getByEntityIdAndVersion(apiId,version,status);
    }

    public void update(CaseInfoDO caseInfoDO) {
        caseInfoDO.setUpdatedBy(ParameterThreadLocal.getName());
        caseInfoMapper.update(caseInfoDO);
    }

    public List<CaseInfoDO> getCaseInfosByEntity(String entityId,Integer type,String owner){
        if(StringUtils.isEmpty(entityId)){
            return Collections.emptyList();
        }
//        Condition<CaseInfoDO> condition=new Condition<>(CaseInfoDO.class);
//        condition.and().andEqual(CaseInfoDO::getEntityId,entityId);
//        if(type!=null){
//            condition.and().andEqual(CaseInfoDO::getEntityType,type);
//        }
//        condition.and().andNotEqual(CaseInfoDO::getStatus,CaseStatusEnum.DISCARD.getCode());
//        return caseInfoMapper.findAllByCondition(condition);
        return caseInfoMapper.getCaseInfosByEntity(entityId,type,owner);
    }

    public List<CaseInfoDO> getByIdsAndOwner(List<Long> ids,String owner,String entityId){
        if(CollectionUtils.isEmpty(ids)){
            return Collections.emptyList();
        }
//        Condition<CaseInfoDO> condition=new Condition<>(CaseInfoDO.class);
//        condition.and().andIn(CaseInfoDO::getId,ids);
//        if(StringUtils.isNotEmpty(owner)){
//            condition.and().andEqual(CaseInfoDO::getOwner,owner);
//        }
//        if(StringUtils.isNotEmpty(entityId)){
//            condition.and().andEqual(CaseInfoDO::getEntityId,entityId);
//        }
//        condition.and().andNotEqual(CaseInfoDO::getStatus,CaseStatusEnum.DISCARD.getCode());
//        return caseInfoMapper.findAllByCondition(condition);
        return caseInfoMapper.getByIdsAndOwner(ids,owner,entityId);
    }

    /**
     * 批量更新用例的项目名称
     * @param req 新项目名，项目ID
     */
    public void updateCaseProject(UpdateCaseProjectReq req) {
        if (StringUtils.isEmpty(req.getProjectId()) || StringUtils.isEmpty(req.getProjectName())) {
            throw new HTestAutoException("项目ID和项目名称不能同时为空！");
        }
        List<CaseInfoDO> caseInfoDOList = caseInfoMapper.queryListByProjectId(req.getProjectId());
        if (CollectionUtils.isNotEmpty(caseInfoDOList)) {
            caseInfoDOList.forEach(caseInfoDO -> {
                CaseInfoDO updateCaseInfo = new CaseInfoDO();
                updateCaseInfo.setId(caseInfoDO.getId());
                updateCaseInfo.setProjectId(req.getProjectId());
                updateCaseInfo.setProjectName(req.getProjectName());
                updateCaseInfo.setUpdatedAt(null);
                caseInfoMapper.update(updateCaseInfo);
            });
        }
    }

    /**
     * 批量更新用例的NodeId， NodeName
     */
    public void updateCaseNode(List<UpdateCaseNodeReq> req) {
        if (CollectionUtils.isEmpty(req)) {
            throw new HTestAutoException("请求信息不能为空！");
        }
        req.forEach(updateCaseNodeReq -> {
            // 更新用例
            if (Objects.nonNull(updateCaseNodeReq.getCaseId())) {
                updateCaseInfoDo(updateCaseNodeReq.getCaseId(), updateCaseNodeReq);
                // 如果是流程用例，还需要更新子用例
                List<FlowSubCase> flowSubCases = flowSubCaseService.getByCaseId(updateCaseNodeReq.getCaseId());
                if (CollectionUtils.isNotEmpty(flowSubCases)) {
                    flowSubCases.forEach(flowSubCase -> {
                        updateCaseInfoDo(flowSubCase.getSubCaseId(), updateCaseNodeReq);
                    });
                }
            }
        });
    }

    public void updateCaseInfoDo(Long caseId, UpdateCaseNodeReq req) {
        CaseInfoDO caseInfo = new CaseInfoDO();
        caseInfo.setId(caseId);
        if (StringUtils.isNotEmpty(req.getNodePath())) {
            caseInfo.setScopeName(req.getNodePath());
        }
        if (StringUtils.isNotEmpty(req.getNodeId())) {
            caseInfo.setScopeId(req.getNodeId());
        }
        if (StringUtils.isNotEmpty(req.getProjectName())) {
            caseInfo.setProjectName(req.getProjectName());
        }
        if (StringUtils.isNotEmpty(req.getProjectId())) {
            caseInfo.setProjectId(req.getProjectId());
        }
        caseInfo.setUpdatedAt(null);
        caseInfoMapper.update(caseInfo);
    }

    public List<UpdateCaseProjectReq> getCaseProjectList() {
        return caseInfoMapper.getCaseProjectList();
    }

    /**
     * 批量刷新首次维护时间
     * 当用例状态为已维护或待维护，且首次维护时间为空时，更新为创建时间
     * @return 更新的记录数
     */
    public int refreshDoneAtTime() {
        return caseInfoMapper.batchUpdateDoneAtByStatus();
    }
}
