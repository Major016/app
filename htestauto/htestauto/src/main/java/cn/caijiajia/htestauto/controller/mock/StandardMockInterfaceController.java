package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import cn.caijiajia.htestauto.common.req.QueryEntityReq;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockInterfaceReq;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockSceneLogListReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.StandardMockInterfaceAndApp;
import cn.caijiajia.htestauto.common.resp.StandardMockReplyLogResp;
import cn.caijiajia.htestauto.common.vo.EntityBasicVO;
import cn.caijiajia.htestauto.domain.StandardMockInterface;
import cn.caijiajia.htestauto.domain.StandardMockReplyLog;
import cn.caijiajia.htestauto.service.mock.StandardMockInterfaceService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/standard/mock/interface")
public class StandardMockInterfaceController {

    @Resource
    private StandardMockInterfaceService standardMockInterfaceService;

    /**
     * 查询Mock接口列表
     *
     * @param req 查询参数
     * @return Mock接口列表
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<StandardMockInterface>> queryList(@RequestBody QueryStandardMockInterfaceReq req) {
        return CommonRespUtils.success(standardMockInterfaceService.queryListPage(req));
    }

    /**
     * 查询Mock接口列表详情
     *
     * @param req 查询参数
     * @return Mock接口列表
     */
    @PostMapping("/list/detail")
    public CommonResp<PageInfo<StandardMockInterfaceAndApp>> queryListDetail(@RequestBody QueryStandardMockInterfaceReq req) {
        return CommonRespUtils.success(standardMockInterfaceService.queryListDetail(req));
    }

    /**
     * 新增Mock接口
     *
     * @param addReq 新增参数
     * @return Mock接口ID
     */
    @PostMapping("/add")
    public CommonResp<Long> addStandardMockInterface(@RequestBody StandardMockInterface addReq) {
        return CommonRespUtils.success(standardMockInterfaceService.addStandardMockInterface(addReq));
    }

    /**
     * 修改Mock接口
     *
     * @param updateReq 修改参数
     * @return Mock接口ID
     */
    @PostMapping("/update")
    public CommonResp<Long> updateStandardMockInterface(@RequestBody StandardMockInterface updateReq) {
        return CommonRespUtils.success(standardMockInterfaceService.updateStandardMockInterface(updateReq));
    }

    /**
     * 查询Mock接口详情
     *
     * @param id Mock接口ID
     * @return Mock接口详情
     */
    @GetMapping("/detail/{id}")
    public CommonResp<StandardMockInterface> getStandardMockInterfaceDetail(@PathVariable Long id) {
        return CommonRespUtils.success(standardMockInterfaceService.getStandardMockInterfaceDetail(id));
    }

    /**
     * 分页查询接口列表
     */
    @PostMapping("/apis/list")
    public CommonResp<PageInfo<EntityBasicVO>> queryApisList(@RequestBody QueryEntityReq req) {
        return CommonRespUtils.success(standardMockInterfaceService.queryApisList(req));
    }

    /**
     * 接口请求日志
     *
     * @param id  接口ID
     * @param req 请求参数
     * @return 接口请求日志列表
     */
    @PostMapping("/log/list/{id}")
    public CommonResp<PageInfo<StandardMockReplyLog>> queryMockInterfaceLogList(@PathVariable Long id,
                                                                                @RequestBody QueryStandardMockInterfaceReq req) {
        return CommonRespUtils.success(standardMockInterfaceService.queryMockInterfaceLogList(id, req));
    }

    /**
     * 获取接口响应日志列表数据
     *
     * @return 接口响应数据
     */
    @PostMapping("/log/scene/list")
    public CommonResp<PageInfo<StandardMockReplyLogResp>> getMockSceneRespLogList(@RequestBody QueryStandardMockSceneLogListReq req) {
        return CommonRespUtils.success(standardMockInterfaceService.getMockSceneRespLogList(req));
    }
}
