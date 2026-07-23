package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.web.AddConfKeywordReq;
import cn.caijiajia.htestauto.common.req.web.EditConfFieldReq;
import cn.caijiajia.htestauto.common.req.web.QueryConfKeywordReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.ConfKeywordFieldVO;
import cn.caijiajia.htestauto.domain.ConfKeyword;
import cn.caijiajia.htestauto.service.ConfKeywordService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 16:21
 **/
@RestController
@RequestMapping("/conf/keyword")
public class ConfKeywordController {

    @Resource
    private ConfKeywordService confKeywordService;

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public CommonResp<ConfKeywordFieldVO> getContentById(@PathVariable Long id) {
        return CommonRespUtils.success(confKeywordService.getContentById(id));
    }

    /** 分页查询 */
    @PostMapping("/list")
    public CommonResp<PageInfo<ConfKeywordFieldVO>> queryList(@RequestBody(required = false) QueryConfKeywordReq req) {
        return CommonRespUtils.success(confKeywordService.queryList(req));
    }

    /** 查询全部 */
    @PostMapping("/list/all")
    public CommonResp<List<ConfKeywordFieldVO>> queryListAll(@RequestBody(required = false)  QueryConfKeywordReq req) {
        return CommonRespUtils.success(confKeywordService.queryListAll(req));
    }

    /** 新增关键字 */
    @PostMapping("/add")
    public CommonResp<Long> addConfKeyword(@RequestBody AddConfKeywordReq req) {
        return CommonRespUtils.success(confKeywordService.add(req));
    }

    /** 修改关键字 */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateConfKeyword(@PathVariable Long id, @RequestBody AddConfKeywordReq req) {
        return confKeywordService.update(id, req);
    }

    @PutMapping("/update/field")
    public CommonResp<String> updateConfField(@RequestBody EditConfFieldReq req) {
        confKeywordService.update(req);
        return CommonRespUtils.success();
    }

    /** 删除关键字，逻辑删除 */
    @DeleteMapping("/del/{id}")
    public CommonResp<String> deleteConfKeyword(@PathVariable Long id) {
        confKeywordService.deleteById(id);
        return CommonRespUtils.success("删除成功");
    }



}
