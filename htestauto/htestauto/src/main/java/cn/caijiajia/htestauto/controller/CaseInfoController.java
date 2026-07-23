package cn.caijiajia.htestauto.controller;

import cn.caijiajia.apicenter.common.dto.ApiDocBase;
import cn.caijiajia.htestauto.common.req.AddSubCaseReq;
import cn.caijiajia.htestauto.common.req.QueryAllCaseReq;
import cn.caijiajia.htestauto.common.req.QuerySubCaseListReq;
import cn.caijiajia.htestauto.common.req.FlowSubCaseSortReq;
import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.req.web.QueryTestEntityReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.CaseAndCaseSetInfoVO;
import cn.caijiajia.htestauto.common.vo.CaseDetailVO;
import cn.caijiajia.htestauto.common.vo.EntityBasicVO;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.EntityTypeEnum;
import cn.caijiajia.htestauto.service.*;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@RestController
@RequestMapping("/case")
public class CaseInfoController {

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private ApiCenterService apiCenterService;

    @Resource
    private TestEntityService testEntityService;

    /** 查询所有用例 */
    @PostMapping("/all/list")
    public CommonResp<PageInfo<CaseInfoDO>> queryAllCase(@RequestBody(required = false) QueryAllCaseReq req) {
        if (req == null) {
            req = new QueryAllCaseReq();
        }
        return CommonRespUtils.success(caseInfoService.queryAllCase(req));
    }

    @PostMapping("/all/caseSet/list")
    public CommonResp<PageInfo<CaseAndCaseSetInfoVO>> queryAllCaseCaseSet(@RequestBody(required = false) QueryAllCaseReq req) {
        if (req == null) {
            req = new QueryAllCaseReq();
        }
        return CommonRespUtils.success(caseInfoService.queryAllCaseCaseSet(req));
    }

    /** 获取用例基本信息 */
    @GetMapping("/get/{id}")
    public CommonResp<CaseDetailVO> getCaseInfo(@PathVariable Long id) {
        return CommonRespUtils.success(caseInfoService.getCaseDetail(id));
    }

    /** 批量删除用例 */
    @PostMapping("/batch/delete")
    public CommonResp<String> deleteCase(@RequestBody List<Long> caseIds) {
        caseInfoService.deleteCase(caseIds);
        return CommonRespUtils.success();
    }

    /** 编辑用例信息 */
    @PostMapping("/edit")
    public CommonResp<String> updateCase(@RequestBody EditCaseInfoReq req) {
        caseInfoService.updateCaseInfo(req);
        return CommonRespUtils.success();
    }

    /** 批量编辑用例状态 */
    @PostMapping("/batch/edit")
    public CommonResp<String> updateCase(@RequestBody BatchEditCaseInfoReq req) {
        caseInfoService.batchUpdateCaseInfo(req);
        return CommonRespUtils.success();
    }

    /** 获取流程用例下的子用例列表
     * @param req 流程用例ID
     * */
    @PostMapping("/sub/list")
    public CommonResp<PageInfo<CaseDetailVO>> getSubCaseList(@RequestBody QuerySubCaseListReq req) {
        return CommonRespUtils.success(caseInfoService.getSubCaseList(req));
    }

    /** 添加子用例，默认添加到末尾
     * @param id 流程用例ID
     * @param req 子用例信息
     * */
    @PostMapping("/sub/add/{id}")
    public CommonResp<Long> addSubCase(@PathVariable Long id, @RequestBody AddSubCaseReq req) {
        return CommonRespUtils.success(caseInfoService.addSubCase(id, req));
    }

    /** 流程用例中删除子用例
     * @param id 流程用例ID
     * @param subCaseIds 子用例ID
     * */
    @PostMapping("/sub/delete/{id}")
    public CommonResp<String> deleteSubCase(@PathVariable Long id, @RequestBody List<Long> subCaseIds) {
        caseInfoService.deleteSubCase(id, subCaseIds);
        return CommonRespUtils.success();
    }

    /** 所有子用例调整顺序 */
    @PostMapping("/sub/sort")
    public CommonResp<List<FlowSubCase>> sortSubCase(@RequestBody FlowSubCaseSortReq req) {
        caseInfoService.sortSubCase(req.getId(), req.getSubCaseIds());
        return CommonRespUtils.success(Collections.emptyList());
    }

    /** 用例添加环境 */
    @PostMapping("/env/add")
    public CommonResp<String> addCaseEnv(@RequestBody CaseEnvReq req) {
        return CommonRespUtils.success();
    }

    /** 用例删除环境 */
    @PostMapping("/env/delete")
    public CommonResp<String> deleteCaseEnv(@RequestBody CaseEnvReq req) {
        return CommonRespUtils.success();
    }

    /** 用例替换环境， 例如：从 DEV --> SIT */
    @PostMapping("/env/replace")
    public CommonResp<String> replaceCaseEnv(@RequestBody ReplaceCaseEnvReq req) {
        return CommonRespUtils.success();
    }

    /** 分页查询测试对象列表 */
    @PostMapping("/entity/list")
    public CommonResp<PageInfo<EntityBasicVO>> queryEntityList(@RequestBody QueryEntityReq req) {
        if (StringUtils.isEmpty(req.getApp())) {
            return CommonRespUtils.success(CommonRespUtils.buildPageResult(Collections.emptyList()));
        }
        if (EntityTypeEnum.API.getCode().equals(req.getType())) {
            PageInfo<EntityBasicVO> result = new PageInfo<>();
            //查询api
            QueryApiListReq queryEntityReq = new QueryApiListReq();
            queryEntityReq.setContext(req.getApp());
            queryEntityReq.setApiName(req.getName());
            queryEntityReq.setUrl(req.getName());
            queryEntityReq.setPageNum(req.getPageNum());
            queryEntityReq.setPageSize(req.getPageSize());
            PageInfo<ApiDocBase> apiList = apiCenterService.queryApiListV3(queryEntityReq);
            BeanUtils.copyProperties(apiList, result);
            result.setList(this.buildEntityBasicV1(req.getApp(), apiList.getList()));
            return CommonRespUtils.success(result);
        }
        //查询数据源
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        QueryTestEntityReq req1 = new QueryTestEntityReq();
        req1.setAppName(req.getApp());
        req1.setPageNum(req.getPageNum());
        req1.setPageSize(req.getPageSize());
        req1.setName(req.getName());
        req1.setType(req.getType());
        if (req.getType() != null) {
            req1.setTypeList(ImmutableList.of(req.getType()));
        }
        List<TestEntity> testEntitieList = testEntityService.getEntityList(req1);
        PageInfo<TestEntity> pageInfo = CommonRespUtils.buildPageResult(testEntitieList);
        PageInfo<EntityBasicVO> finalResult = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, finalResult);
        finalResult.setList(this.buildEntityBasicV2(testEntitieList));
        return CommonRespUtils.success(finalResult);
    }

    private List<EntityBasicVO> buildEntityBasicV1(String app, List<ApiDocBase> apiDocBaseList) {
        if (CollectionUtils.isEmpty(apiDocBaseList)) {
            return Collections.emptyList();
        }
        return apiDocBaseList.stream().map(apiDocBase -> EntityBasicVO.builder()
                .entityId(apiDocBase.getApiId())
                .entityApp(app)
                .entityVersion(apiDocBase.getApiVersion())
                .entityType(EntityTypeEnum.API.getCode())
                .entityName(apiDocBase.getApiName())
                .apiStatus(apiDocBase.getApiStatus().name())
                .apiPath(apiDocBase.getUrl())
                .apiMethod(apiDocBase.getMethod())
                .build()).collect(Collectors.toList());
    }

    private List<EntityBasicVO> buildEntityBasicV2(List<TestEntity> testEntitieList) {
        if (CollectionUtils.isEmpty(testEntitieList)) {
            return Collections.emptyList();
        }
        return testEntitieList.stream().map(testEntity -> EntityBasicVO.builder()
                .entityId(testEntity.getKey())
                .entityApp(testEntity.getAppName())
                .entityType(testEntity.getType())
                .entityName(testEntity.getName())
                .apiStatus(testEntity.getStatus())
                .entityVersion(testEntity.getVersion())
                .build()).collect(Collectors.toList());
    }

    /**
     * 查询流程用例下的子用例及单用例
     */
    @PostMapping("/list/search")
    public CommonResp<PageInfo<CaseDetailVO>> getSingleOrSubCaseList(@RequestBody QuerySubCaseListReq req) {
        return CommonRespUtils.success(caseInfoService.getSingleAndSubCaseList(req));
    }

    /**
     * 复制流程子用例
     */
    @PostMapping("/sub/copy")
    public CommonResp<String> singleAndSubCaseCopy(@RequestBody FlowSubCaseSortReq req) {
        caseInfoService.copySingleAndSubCase(req);
        return CommonRespUtils.success();
    }
    /**
     * 同步修改，HTestAuto中本模块所属用例的模块名称
     */
    @PostMapping("/update/scope")
    public CommonResp<String> updateTestScopeName(@RequestBody EditTestScope editTestScope){
        caseInfoService.updateTestScopeName(editTestScope);
        return CommonRespUtils.success();
    }

    /**
     * 刷新首次维护时间
     * 当用例状态为已维护或待维护，且首次维护时间为空时，更新为创建时间
     */
    @PostMapping("/refresh/doneAt")
    public CommonResp<Integer> refreshDoneAtTime() {
        int count = caseInfoService.refreshDoneAtTime();
        return CommonRespUtils.success(count);
    }

}
