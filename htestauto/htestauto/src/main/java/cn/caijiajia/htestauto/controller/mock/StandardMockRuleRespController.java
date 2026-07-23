package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.MockHeaderMapResp;
import cn.caijiajia.htestauto.domain.MockResp;
import cn.caijiajia.htestauto.domain.StandardMockRuleResp;
import cn.caijiajia.htestauto.service.mock.StandardMockRuleRespService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 标准Mock规则响应控制器
 * 用于处理Mock规则响应的相关接口
 */
@RestController
@RequestMapping("/standard/mock/resp")
public class StandardMockRuleRespController {

    @Resource
    private StandardMockRuleRespService standardMockRuleRespService;
    
    /**
     * 获取标准Mock规则响应详情
     * @param id Mock规则响应ID
     * @return 返回Mock规则响应详情信息
     */
    @GetMapping("/detail/{id}")
    public CommonResp<StandardMockRuleResp> getStandardMockRuleRespDetail(@PathVariable Long id) {
        return CommonRespUtils.success(standardMockRuleRespService.getStandardMockRuleRespDetail(id));
    }

    /**
     * 保存或更新标准Mock规则响应
     * @param id Mock规则响应ID
     * @param req Mock规则响应请求体
     * @return 返回保存或更新后的Mock规则响应ID
     */
    @PostMapping("/save/{id}")
    public CommonResp<Long> saveOrUpdateStandardMockRuleResp(@PathVariable Long id,
                                                          @RequestBody StandardMockRuleResp req) {
        return CommonRespUtils.success(standardMockRuleRespService.saveOrUpdateStandardMockRuleResp(id, req));
    }

    @PostMapping ("/save/header/{id}")
    public CommonResp<Integer> saveRespHeader(@PathVariable Long id,
                                           @RequestBody StandardMockRuleResp req) {
        return CommonRespUtils.success(standardMockRuleRespService.saveRespHeader(id, req));
    }

    @PostMapping("/get/mock/resp/info")
    public MockHeaderMapResp getMockRespInfo(@RequestBody String req) throws InterruptedException {
        return standardMockRuleRespService.getStandardMockRespInfo(req);
    }
}
