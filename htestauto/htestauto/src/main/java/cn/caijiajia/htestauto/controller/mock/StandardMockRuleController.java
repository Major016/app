package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.StandardMockRuleResp;
import cn.caijiajia.htestauto.service.mock.StandardMockRuleService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/standard/mock/rule")
public class StandardMockRuleController {

    @Resource
    private StandardMockRuleService standardMockRuleService;

    /**
     * 获取规则详情
     * @param id 场景ID
     * @return 规则详情
     */
    @GetMapping("/detail/{id}")
    public CommonResp<StandardMockRuleResp> getStandardMockRuleDetail(@PathVariable Long id) {
        return  CommonRespUtils.success(standardMockRuleService.getStandardMockRuleDetail(id));
    }

    /**
     * 新增规则
     * @param id 场景ID
     * @param req 规则详情
     * @return 规则ID
     */
    @PostMapping("/save/{id}")
    public CommonResp<String> saveOrUpdateStandardMockRule(@PathVariable Long id,
                                                         @RequestBody StandardMockRuleResp req) {
        return CommonRespUtils.success(standardMockRuleService.saveOrUpdateStandardMockRule(id, req));
    }

}
