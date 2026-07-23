package cn.caijiajia.htestcoverage.controller;

import cn.caijiajia.htestcoverage.common.req.IncrementalCoverageReq;
import cn.caijiajia.htestcoverage.common.req.QueryIncrementalDetailReq;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.common.resp.IncrementalReportResp;
import cn.caijiajia.htestcoverage.service.IncrementalForwardService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incremental")
public class IncrementalForwardController {
    @Autowired
    IncrementalForwardService incrementalForwardService;

    @PostMapping("/generate")
    public CommonResp generate(@RequestBody IncrementalCoverageReq req) {
        return incrementalForwardService.generate(req);
    }

    @PostMapping("/list")
    public CommonResp<PageInfo<IncrementalReportResp>> query(@RequestBody QueryIncrementalDetailReq req) {
        return incrementalForwardService.queryList(req);
    }
}
