package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AddEntryParamReq;
import cn.caijiajia.htestauto.common.req.AddEntryReq;
import cn.caijiajia.htestauto.common.req.QueryEntryInfoReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.EntryInfoParamVO;
import cn.caijiajia.htestauto.domain.EntryInfo;
import cn.caijiajia.htestauto.service.EntryInfoService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@RestController
public class EntryInfoController {

    @Resource
    private EntryInfoService entryInfoService;

    /**
     * 查询所有执行入口
     */
    @GetMapping("/entry/all")
    public CommonResp<List<EntryInfo>> queryEntryInfo(@RequestParam(required = false) String name, @RequestParam(required = false) Integer type) {
        QueryEntryInfoReq req = new QueryEntryInfoReq();
        req.setName(name);
        if (type != null) {
            req.setTypeList(ImmutableList.of(type));
        }
        return CommonRespUtils.success(entryInfoService.query(req));
    }

    /**
     * 查询执行入口，分页
     */
    @PostMapping("/entry/list")
    public CommonResp<PageInfo<EntryInfo>> queryEntryInfo(@RequestBody QueryEntryInfoReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<EntryInfo> entryInfoList = entryInfoService.query(req);
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(entryInfoList));
    }

    /**
     * 新增执行入口
     */
    @PostMapping("/entry/add")
    public CommonResp<Long> saveEntryInfo(@RequestBody AddEntryReq req) {
        return CommonRespUtils.success(entryInfoService.save(req));
    }

    /**
     * 查询执行入口详情
     *
     * @param id 执行入口ID
     */
    @GetMapping("/entry/get/{id}")
    public CommonResp<EntryInfoParamVO> getEntryInfo(@PathVariable Long id) {
        return CommonRespUtils.success(entryInfoService.getEntryInfoWithParam(id));
    }

    /**
     * 更新执行入口
     */
    @PutMapping("/entry/update/{id}")
    public CommonResp<Long> updateEntryInfo(@PathVariable Long id, @RequestBody AddEntryReq req) {
        return CommonRespUtils.success(entryInfoService.update(id, req));
    }

    /**
     * 新增执行入口-参数
     */
    @PostMapping("/entry/param/add")
    public CommonResp<Long> addEntryParamInfo(@RequestBody AddEntryParamReq req) {
        return CommonRespUtils.success(entryInfoService.saveEntryParam(req));
    }

    /**
     * 更新执行入口-参数
     */
    @PostMapping("/entry/param/update/{id}")
    public CommonResp<Long> addEntryParamInfo(@PathVariable Long id, @RequestBody AddEntryParamReq req) {
        return CommonRespUtils.success(entryInfoService.updateEntryParam(id, req));
    }

    /**
     * 删除执行入口-参数
     */
    @DeleteMapping("/entry/param/delete/{id}")
    public CommonResp<Long> deleteEntryParamInfo(@PathVariable Long id) {
        return CommonRespUtils.success(entryInfoService.deleteEntryParam(id));
    }
}
