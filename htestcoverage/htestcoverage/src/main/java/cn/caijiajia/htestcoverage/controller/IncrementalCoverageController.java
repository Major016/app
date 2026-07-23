package cn.caijiajia.htestcoverage.controller;

import cn.caijiajia.htestcoverage.common.enums.CodeEnum;
import cn.caijiajia.htestcoverage.common.req.IncrementalCoverageReq;
import cn.caijiajia.htestcoverage.common.req.QueryIncrementalDetailReq;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.common.resp.IncrementalReportResp;
import cn.caijiajia.htestcoverage.service.IncrementalCoverageService;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incrementalCoverage")
@Api(tags = "jacoco测试覆盖率相关接口")
public class IncrementalCoverageController {

    @Autowired
    IncrementalCoverageService incrementalCoverageService;

    @PostMapping("/generate")
    public CommonResp<IncrementalCoverageReq> generate(@RequestBody IncrementalCoverageReq req) {
        try {
            return incrementalCoverageService.generateReport(req);
        } catch (Exception e) {
            return CommonResp.fail(CodeEnum.SERVICE_ERROR, e.getMessage());
        }
    }

    @PostMapping("/list")
    public CommonResp<PageInfo<IncrementalReportResp>> list(@RequestBody QueryIncrementalDetailReq req) {
        return CommonResp.success(incrementalCoverageService.list(req));
    }
}


