package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockAppReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.StandardMockApplication;
import cn.caijiajia.htestauto.service.mock.StandardMockApplicationService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/standard/mock/application")
public class StandardMockApplicationController {

    @Resource
    private StandardMockApplicationService standardMockApplicationService;

    /**
     * 查询Mock应用列表
     * @param req 查询参数
     * @return Mock应用列表
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<StandardMockApplication>> queryList(@RequestBody QueryStandardMockAppReq req) {
        return CommonRespUtils.success(standardMockApplicationService.queryList(req));
    }

    /**
     * 新增Mock应用
     * @param addReq 新增参数
     * @return Mock应用ID
     */
    @PostMapping("/add")
    public CommonResp<Long> addStandardMockApplication(@RequestBody StandardMockApplication addReq) {
        return CommonRespUtils.success(standardMockApplicationService.addStandardMockApplication(addReq));
    }

    /**
     * 修改Mock应用
     * @param updateReq 修改参数
     * @return Mock应用ID
     */
    @PostMapping("/update")
    public CommonResp<Long> updateStandardMockApplication(@RequestBody StandardMockApplication updateReq) {
        return CommonRespUtils.success(standardMockApplicationService.updateStandardMockApplication(updateReq));
    }

    /**
     * 查询Mock应用详情
     * @param id Mock应用ID
     * @return Mock应用详情
     */
    @GetMapping("/detail/{id}")
    public CommonResp<StandardMockApplication> getStandardMockApplicationDetail(@PathVariable Long id) {
        return CommonRespUtils.success(standardMockApplicationService.getStandardMockApplicationDetail(id));
    }

}
