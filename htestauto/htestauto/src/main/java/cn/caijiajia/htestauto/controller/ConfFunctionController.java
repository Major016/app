package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AddConfFunctionReq;
import cn.caijiajia.htestauto.common.req.DebugScriptReq;
import cn.caijiajia.htestauto.common.req.QueryConfFunctionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.ModuleDetailResp;
import cn.caijiajia.htestauto.common.vo.FunctionListVO;
import cn.caijiajia.htestauto.domain.ConfFunction;
import cn.caijiajia.htestauto.service.ConfFunctionService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * @author chenxiao
 * @date 2024/3/12
 */
@RestController
@RequestMapping("/conf/function")
public class ConfFunctionController {

    @Resource
    private ConfFunctionService confFunctionService;

    /** 调试python脚本 */
    @PostMapping("/debug")
    public CommonResp<String> debugScript(@RequestBody DebugScriptReq req) {
        //TODO 调用执行引擎运行python脚本
        return CommonRespUtils.success();
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public CommonResp<FunctionListVO> getById(@PathVariable Long id) {
        return CommonRespUtils.success(confFunctionService.getById(id));
    }

    /** 分页查询 */
    @PostMapping("/list")
    public CommonResp<PageInfo<FunctionListVO>> queryList(@RequestBody(required = false) QueryConfFunctionReq req) {
        if (req == null) {
            req = new QueryConfFunctionReq();
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
//        return CommonRespUtils.success(CommonRespUtils.buildPageResult(confFunctionService.queryList(req)));
        return CommonRespUtils.success(confFunctionService.queryList(req));
    }

    /** 新增函数 */
    @PostMapping("/add")
    public CommonResp<Long> addConfFunction(@RequestBody AddConfFunctionReq req) {
        return CommonRespUtils.success(confFunctionService.add(req));
    }

    /** 修改函数 */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateConfFunction(@PathVariable Long id, @RequestBody AddConfFunctionReq req) {
        return confFunctionService.update(id, req);
    }

    /** 删除函数，逻辑删除 */
    @DeleteMapping("/{id}")
    public CommonResp<String> deleteConfFunction(@PathVariable Long id) {
        confFunctionService.deleteById(id);
        return CommonRespUtils.success();
    }

    /** 模块列表 */
    @PostMapping("/module/list")
    public CommonResp<PageInfo<FunctionListVO>> queryModuleList(@RequestBody(required = false) QueryConfFunctionReq req) {
        if (req == null) {
            req = new QueryConfFunctionReq();
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        return CommonRespUtils.success(confFunctionService.queryModuleList(req));
    }

    /** 新增模块 */
    @PostMapping("/module/add")
    public CommonResp<Long> addModule(@RequestBody AddConfFunctionReq req) {
        return CommonRespUtils.success(confFunctionService.add(req));
    }

    /** 模块基本信息 */
    @GetMapping("/module/{id}")
    public CommonResp<ModuleDetailResp> getModuleById(@PathVariable Long id) {
        return CommonRespUtils.success(confFunctionService.getModuleById(id));
    }

    @PutMapping("/module/update/{id}")
    public CommonResp<String> updateModule(@PathVariable Long id, @RequestBody AddConfFunctionReq req) {
        return confFunctionService.updateModule(id, req);
    }

    /** 模块逻辑：代码下载 */
    @GetMapping("/module/download/{id}")
    public CommonResp<Long> downloadModule(@PathVariable Long id, HttpServletResponse httpServletResponse) {
        return CommonRespUtils.success(confFunctionService.downloadModule(id, httpServletResponse));
    }

    @GetMapping("/module/download0/{id}")
    public CommonResp<String> downloadModule(@PathVariable Long id) {
        confFunctionService.downloadModule(id);
        return CommonRespUtils.success();
    }

    @GetMapping("/module/download1/{id}")
    public ResponseEntity<InputStreamResource> downloadCodeDetail(@PathVariable Long id) throws IOException {
        ConfFunction func = confFunctionService.getFuncById(id);
        // 将 codeDetail 内容转换为字节流
        byte[] contentBytes = func.getCodeDetail().getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(contentBytes);

        // 设置 HTTP 响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=codeDetail.py"); // 下载文件名
//        headers.add(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE); // 文件类型为纯文本

        // 返回文件流
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(contentBytes.length)
                .contentType(MediaType.parseMediaType(MediaType.TEXT_PLAIN_VALUE))
                .body(new InputStreamResource(inputStream));
    }

}
