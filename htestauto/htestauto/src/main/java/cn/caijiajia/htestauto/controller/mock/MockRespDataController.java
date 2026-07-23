package cn.caijiajia.htestauto.controller.mock;

import cn.caijiajia.htestauto.common.req.SetItemsReq;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamDefaultReq;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamValueReq;
import cn.caijiajia.htestauto.common.req.mock.SetMockParamValueV2Req;
import cn.caijiajia.htestauto.common.resp.CommonResp;

import cn.caijiajia.htestauto.dto.ApiRespInfo;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.dto.enums.MockReqSourceEnum;
import cn.caijiajia.htestauto.service.mock.MockRespDataService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/20 17:14
 **/
@RestController
@RequestMapping("/standard/mock/scene")
@Api(value = "MOCK响应参数数据相关")
public class MockRespDataController {

    @Resource
    private MockRespDataService mockRespDataService;

    /**
     * 获取用例数据
     * id 场景id
     */
    @GetMapping("/resp/data/{id}")
    @ApiOperation("获取接口响应参数-带差异信息")
    public CommonResp<List<CaseDataVO>> getMockApiRespData(@PathVariable Long id,
                                                        @RequestParam(required = false, defaultValue = "SIT") String env) {
        return CommonRespUtils.success(mockRespDataService.getMockApiRespData(id, env));
    }

    /** 设置参数值 */
    @ApiOperation("设置接口请求参数值")
    @PostMapping("/resp/data/set")
    public CommonResp<String> setParamKeyValue(@RequestBody SetMockParamValueReq req) {
        mockRespDataService.setMockRespParamValue(req);
        return CommonRespUtils.success();
    }

    /** 清空参数值
     *  设置为null或者empty
     *  批量设置为null或者empty
     *  设置为null或者empty
     */
    @PostMapping("/resp/data/set/v2")
    public CommonResp<String> setParamKeyValue(@RequestBody SetMockParamValueV2Req req) {
        mockRespDataService.setMockRespParamValueV2(req);
        return CommonRespUtils.success();
    }

    /** 增删改resp_body里面的items */
    @PostMapping("/resp/data/items/set")
    public CommonResp<String> setItemsValue(@RequestBody SetItemsReq req) {
        mockRespDataService.setMockRespItemsValue(req);
        return CommonRespUtils.success();
    }

    /** 恢复参数为默认值。若默认值为null，则删除数据 */
    @PostMapping("/resp/data/default")
    public CommonResp<String> setParamDefaultValue(@RequestBody SetMockParamDefaultReq req) {
        mockRespDataService.recoverMockParamDefaultValue(req);
        return CommonRespUtils.success();
    }

    @ApiOperation("接口响应参数解析组装")
    @GetMapping("/resp/data/parse")
    public CommonResp<ApiRespInfo> parseMockRespData(@RequestParam Long sceneId,
                                                     @RequestParam(required = false, defaultValue = "SIT") String env,
                                                     @RequestBody MockRespRequest mockRespRequest) {

        return CommonRespUtils.success(mockRespDataService.getApiRespData(sceneId, env, mockRespRequest, MockReqSourceEnum.GATEWAY.getType()));
    }
}
