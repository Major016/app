package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.ScopeInfoVO;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@RestController
@RequestMapping
public class HTestOneController {

    @Resource
    private HTestOneComp hTestOneComp;


    /** 根据名称搜索模块 */
    @GetMapping("/scope/list")
    public CommonResp<List<ScopeInfoVO>> getScope(@RequestParam(required = false) String name) {
        return CommonRespUtils.success(hTestOneComp.queryScopeNyName(name));
    }
}
