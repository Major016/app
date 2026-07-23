package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.web.EntityVO;
import cn.caijiajia.htestauto.common.req.web.QueryTestEntityReq;
import cn.caijiajia.htestauto.common.req.web.SectionSortReq;
import cn.caijiajia.htestauto.common.req.web.TaskEntityBasicVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.TestEntity;
import cn.caijiajia.htestauto.service.TestEntityService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author hanmei
 * @Description 模板维护
 * @Date 2024/8/19 14:39
 **/
@RestController
@RequestMapping("/entity")
public class TestEntityController {

    @Autowired
    private TestEntityService testEntityService;

    /** 查询模板列表 */
    @PostMapping("/list")
    public CommonResp<PageInfo<TestEntity>> getEntityList(@RequestBody QueryTestEntityReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(testEntityService.getEntityList(req)));
    }

    @PostMapping("/add")
    public CommonResp<Long> addWebToEntity(@RequestBody TaskEntityBasicVO taskEntityBasicVO) {

        // 添加模板
        return CommonRespUtils.success(testEntityService.saveEntity(taskEntityBasicVO));
    }

    @PostMapping("/edit")
    public CommonResp<String> editEntity(@RequestBody EntityVO testEntityVO) {
        testEntityService.updateEntityVO(testEntityVO);
        return CommonRespUtils.success();
    }

    /**
     * 删除模板
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public CommonResp<String> deleteEntity(@PathVariable Long id) {
        testEntityService.deleteById(id);
        return CommonRespUtils.success();
    }

    /** 获取模板基本信息 */
    @GetMapping("/get/{id}")
    public CommonResp<TestEntity> getTestEntity(@PathVariable Long id) {

        return CommonRespUtils.success(testEntityService.getEntityById(id));
    }

    /** 获取模板信息 */
    @GetMapping("/getAll")
    public CommonResp<List<TestEntity>> getAllTestSection() {
        return CommonRespUtils.success(testEntityService.getAllTestEntity());
    }

    /** 获取模板下所有片段步骤信息 */
    @GetMapping("get/content/{id}")
    public CommonResp<TestEntityContentVO> getEntityContent(@PathVariable Long id) {
        return CommonRespUtils.success(testEntityService.getEntityContent(id));
    }

    /** 模板里片段、步骤调整顺序 */
    @PostMapping("/element/move")
    public CommonResp sortSection(@RequestBody SectionSortReq req) {
        testEntityService.sortSection(req);
        return CommonRespUtils.success();
    }



}
