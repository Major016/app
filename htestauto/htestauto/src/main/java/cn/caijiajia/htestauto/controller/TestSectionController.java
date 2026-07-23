package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.web.AddTestSectionReq;
import cn.caijiajia.htestauto.common.req.web.EditTestSectionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.TestSection;
import cn.caijiajia.htestauto.service.TestSectionService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author hanmei
 * @Description 模板内容管理
 * @Date 2024/8/20 16:45
 **/
@RestController
@RequestMapping("/entity/section")
public class TestSectionController {

    @Autowired
    private TestSectionService testSectionService;

    /** 获取模板片段信息 */
    @GetMapping("/get/{id}")
    public CommonResp<TestSection> getTestSection(@PathVariable Long id) {
        return CommonRespUtils.success(testSectionService.getTestSectionById(id));
    }

    /** 添加模板片段信息 */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody AddTestSectionReq testSectionReq) {
        return CommonRespUtils.success(testSectionService.addTestSection(testSectionReq));
    }

    /** 删除模板片段信息 */
    @GetMapping("/del/{id}")
    public CommonResp deleteTestSection(@PathVariable("id") Long id) {
        testSectionService.deleteTestSection(id);
        return CommonRespUtils.success();
    }

    /** 编辑模板片段信息 */
    @PostMapping("/edit")
    public CommonResp editTestSection(@RequestBody EditTestSectionReq req) {
        testSectionService.editTestSection(req);
        return CommonRespUtils.success();
    }

    /** 获取模板的所有片段信息 */
    @GetMapping("/getAll/{entityId}")
    public CommonResp<List<TestSection>> getAllTestSection(@PathVariable Long entityId) {
        return CommonRespUtils.success(testSectionService.getAllTestSectionByEntityId(entityId));
    }
}
