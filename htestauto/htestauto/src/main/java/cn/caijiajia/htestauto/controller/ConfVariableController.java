package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AddConfVariableReq;
import cn.caijiajia.htestauto.common.req.QueryConfVariableReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.ConfVariableVO;
import cn.caijiajia.htestauto.domain.ConfVariable;
import cn.caijiajia.htestauto.service.ConfVariableService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@RestController
@RequestMapping("/conf/variable")
public class ConfVariableController {

    @Resource
    private ConfVariableService confVariableService;

    /** 查询变量列表 */
    @PostMapping("/list")
    public CommonResp<PageInfo<ConfVariable>> query(@RequestBody QueryConfVariableReq req) {
        if (req == null) {
            req = new QueryConfVariableReq();
        }
        return CommonRespUtils.success(confVariableService.queryList(req));
    }

    /** 新增变量 */
    @PostMapping("/add")
    public CommonResp<Long> addConfVariable(@RequestBody AddConfVariableReq req) {
        return CommonRespUtils.success(confVariableService.save(req));
    }

    /** 更新变量 */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateConfVariable(@PathVariable Long id, @RequestBody AddConfVariableReq req) {
        confVariableService.update(id, req);
        return CommonRespUtils.success();
    }

    /** 获取变量详情 */
    @GetMapping("/{id}")
    public CommonResp<ConfVariableVO> getConfVariable(@PathVariable Long id) {
        return CommonRespUtils.success(confVariableService.getById(id));
    }

    /** 标记删除变量 */
    @DeleteMapping("/{id}")
    public CommonResp<String> deleteConfVariable(@PathVariable Long id) {
        confVariableService.deleteById(id);
        return CommonRespUtils.success();
    }
}
