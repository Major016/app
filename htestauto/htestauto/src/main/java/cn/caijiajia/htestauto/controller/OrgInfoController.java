package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.OrgInfoQueryReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.OrgInfoResp;
import cn.caijiajia.htestauto.common.vo.UserOrgVO;
import cn.caijiajia.htestauto.service.InnerSsoCacheService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@RestController
public class OrgInfoController {

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    /** 获取用户信息 */
    @GetMapping("/orgInfo/listOrgUsers")
    public CommonResp<List<UserOrgVO>> listUserOrg(@RequestParam(required = false) String name) {
        return CommonRespUtils.success(innerSsoCacheService.listOrgUsers(name));
    }

    @PostMapping("/orgInfo/list")
    public CommonResp<List<OrgInfoResp>> listOrg(@RequestBody OrgInfoQueryReq queryReq){
        return CommonRespUtils.success(innerSsoCacheService.listOrg(queryReq));
    }
}
