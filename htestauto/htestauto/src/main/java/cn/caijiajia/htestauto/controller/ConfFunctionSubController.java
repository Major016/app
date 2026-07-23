package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.func.AddSubFuncReq;
import cn.caijiajia.htestauto.common.req.func.QuerySubFuncListReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.ConfFuncSubDetailResp;
import cn.caijiajia.htestauto.common.resp.EditSubFuncReq;

import cn.caijiajia.htestauto.domain.ConfFunctionSub;
import cn.caijiajia.htestauto.service.ConfFunctionSubService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/8 17:21
 **/

@RestController
@RequestMapping("/module/sub/func")
public class ConfFunctionSubController {

    @Resource
    private ConfFunctionSubService confFunctionSubService;

    /** 函数列表 */
    @PostMapping("/list")
    public CommonResp<PageInfo<ConfFunctionSub>> queryModuleFuncPage(@RequestBody(required = false) QuerySubFuncListReq req) {
        if (req == null) {
            return CommonRespUtils.error("参数不能为空");
        }

        return CommonRespUtils.success(CommonRespUtils.buildPageResult(confFunctionSubService.queryModuleFuncPage(req)));
    }

    /** 添加函数 */
    @PostMapping("/add")
    public CommonResp<String> addSubConfFunction(@RequestBody AddSubFuncReq req) {
        if (req == null) {
            return CommonRespUtils.error("参数不能为空");
        }

        return confFunctionSubService.addSubConfFunction(req);
    }

    /** 查看函数 */
    @GetMapping("/{id}")
    public CommonResp<ConfFuncSubDetailResp> getSubFuncDetail(@PathVariable Long id) {
        if (id == null) {
            return CommonRespUtils.error("参数不能为空");
        }

        return CommonRespUtils.success(confFunctionSubService.getSubFuncDetail(id));
    }

    /** 更新函数基本信息 */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateSubFuncBaseInfo(@PathVariable Long id, @RequestBody EditSubFuncReq req) {

        return confFunctionSubService.updateSubFuncBaseInfo(id, req);
    }

    @PutMapping("/save/{id}")
    public CommonResp<String> updateSubFuncCode(@PathVariable Long id,@RequestBody EditSubFuncReq req) {
        if (req == null) {
            return CommonRespUtils.error("参数不能为空");
        }

        return confFunctionSubService.updateSubFuncCode(id, req);
    }

    @GetMapping("/parse/{id}")
    public CommonResp<String> parseFunction(@PathVariable Long id){

        confFunctionSubService.parseSubFunction(id);
        return CommonRespUtils.success();
    }

    @PostMapping("/parse/batch")
    public CommonResp<String> parseFunction(@RequestBody List<Long> ids){
        confFunctionSubService.batchParseSubFunction(ids);
        return CommonRespUtils.success();
    }

}
