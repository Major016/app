package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.req.SortCaseActionReq;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockSceneReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneAndInterface;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.domain.CaseDataAssert;
import cn.caijiajia.htestauto.domain.StandardMockRuleConfig;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.service.mock.StandardMockSceneService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/standard/mock/scene")
public class StandardMockSceneController {

    @Resource
    private StandardMockSceneService standardMockSceneService;

    /**
     * 查询Mock场景列表
     *
     * @param req 查询参数
     * @return Mock场景列表
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<StandardMockScene>> queryList(@RequestBody QueryStandardMockSceneReq req) {
        return CommonRespUtils.success(standardMockSceneService.queryListPage(req));
    }

    /**
     * 查询Mock场景列表详情
     *
     * @param req 查询参数
     * @return Mock场景列表
     */
    @PostMapping("/list/detail")
    public CommonResp<PageInfo<StandardMockSceneAndInterface>> queryListDetail(@RequestBody QueryStandardMockSceneReq req) {
        return CommonRespUtils.success(standardMockSceneService.queryListDetail(req));
    }
    /**
     * 新增Mock场景
     *
     * @param addReq 新增参数
     * @return Mock场景ID
     */
    @PostMapping("/add")
    public CommonResp<Long> addStandardMockScene(@RequestBody StandardMockScene addReq) {
        return CommonRespUtils.success(standardMockSceneService.addStandardMockScene(addReq));
    }

    /**
     * 修改Mock场景
     *
     * @param updateReq 修改参数
     * @return Mock场景ID
     */
    @PutMapping("/update/{id}")
    public CommonResp<Long> updateStandardMockScene(@PathVariable Long id, @RequestBody StandardMockScene updateReq) {
        return CommonRespUtils.success(standardMockSceneService.updateStandardMockScene(id, updateReq));
    }

    //todo 切换接口，或者接口版本时，需要重新初始化mockRespData表数据

    /**
     * 查询Mock场景详情
     *
     * @param id Mock接口ID
     * @return Mock场景详情
     */
    @GetMapping("/detail/{id}")
    public CommonResp<StandardMockSceneDetail> getStandardMockSceneDetail(@PathVariable Long id) {
        return CommonRespUtils.success(standardMockSceneService.getStandardMockSceneDetail(id));
    }

    /**
     * 查询Mock场景-策略-函数信息
     *
     * @param type Mock规则类型
     * @return Mock函数信息
     */
    @GetMapping("/rule/func/config")
    public CommonResp<List<StandardMockRuleConfig>> getRuleFuncConfig(@RequestParam(value = "type", required = false) String type,
                                                                  @RequestParam(value = "column", required = false) String column) {
        return CommonRespUtils.success(standardMockSceneService.getRuleFuncConfig(type, column));
    }

    /**
     * 查询Mock场景-策略-函数信息
     *
     * @param type Mock规则类型
     * @return Mock函数信息
     */
    @GetMapping("/rule/operation/config")
    public CommonResp<List<StandardMockRuleConfig>> getRuleOperationConfig(@RequestParam(value = "type", required = false) String type,
                                                                           @RequestParam(value = "column", required = false) String column,
                                                                           @RequestParam(value = "functionType", required = false) String functionType) {
        return CommonRespUtils.success(standardMockSceneService.getRuleOperationConfig(type, column, functionType));
    }


    /** Mock场景排序 */
    @PostMapping("/set/sort")
    @ApiOperation("Mock场景排序")
    public CommonResp<List<StandardMockSceneAndInterface>> setStandardMockSceneSort(@RequestBody List<Long> ids) {
        standardMockSceneService.setStandardMockSceneSort(ids);
        return CommonRespUtils.success(Collections.emptyList());
    }
}
