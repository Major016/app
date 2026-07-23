package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.CommonConfigAddReq;
import cn.caijiajia.htestconfig.common.req.CommonConfigQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.CommonConfig;
import cn.caijiajia.htestconfig.service.CommonConfigService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 通用配置控制器
 */
@RestController
@RequestMapping("/common/config")
@Slf4j
public class CommonConfigController {

    @Resource
    private CommonConfigService commonConfigService;

    /**
     * 分页查询配置
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<CommonConfig>> list(@RequestBody(required = false) CommonConfigQueryReq req,
                                                    @RequestParam(defaultValue = "1") int pageNum,
                                                    @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.getSuccess(commonConfigService.queryList(req, pageNum, pageSize));
    }

    /**
     * 根据ID查询配置
     */
    @GetMapping("/{id}")
    public CommonResp<CommonConfig> get(@PathVariable Long id) {
        return CommonRespUtil.getSuccess(commonConfigService.getById(id));
    }

    /**
     * 根据配置键查询配置
     */
    @GetMapping("/key/{configKey}")
    public CommonResp<CommonConfig> getByConfigKey(@PathVariable String configKey) {
        return CommonRespUtil.getSuccess(commonConfigService.getByConfigKey(configKey));
    }

    /**
     * 新增配置
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody CommonConfigAddReq req) {
        return CommonRespUtil.getSuccess(commonConfigService.save(req));
    }

    /**
     * 更新配置
     */
    @PutMapping("/update")
    public CommonResp<String> update(@RequestBody CommonConfig req) {
        commonConfigService.update(req);
        return CommonRespUtil.getSuccess("更新成功");
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        commonConfigService.deleteById(id);
        return CommonRespUtil.getSuccess("删除成功");
    }
}

