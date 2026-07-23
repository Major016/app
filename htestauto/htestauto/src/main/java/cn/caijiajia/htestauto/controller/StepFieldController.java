package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.web.EditStepFieldReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.service.StepFieldService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/26 15:18
 **/
@RestController
@RequestMapping("/step/field")
public class StepFieldController {

    @Autowired
    private StepFieldService stepFieldService;

    /**
     * 编辑步骤字段
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateStepField(@PathVariable Long id, @RequestBody EditStepFieldReq req) {
        stepFieldService.update(id, req);
        return CommonRespUtils.success();
    }
}



