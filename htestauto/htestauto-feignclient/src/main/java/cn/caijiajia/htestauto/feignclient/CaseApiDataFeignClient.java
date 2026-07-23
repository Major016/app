package cn.caijiajia.htestauto.feignclient;

import cn.caijiajia.htestauto.common.ServiceConstant;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@FeignClient(value=ServiceConstant.SERVICE_NAME,path=ServiceConstant.ROOT_URL)
public interface CaseApiDataFeignClient {

    @GetMapping("/case/data/{id}")
    CommonResp<List<CaseDataVO>> getCaseData(@PathVariable("id") Long id, @RequestParam(value = "env", required = false, defaultValue = "SIT") String env);

    @GetMapping("/case/data/resp/{id}")
    CommonResp<List<CaseDataVO>> getCaseApiRespParam(@PathVariable("id") Long id);

    @GetMapping("/web/case/data/{id}")
    CommonResp<TestEntityContentVO> getWebCaseData(@PathVariable("id") Long id,
                                                   @RequestParam(value = "env", required = false, defaultValue = "SIT") String env,
                                                   @RequestParam(value = "flag", required = false) Integer flag);

    /** 获取模板下所有片段步骤信息 */
    @GetMapping("/entity/get/content/{id}")
    CommonResp<TestEntityContentVO> getEntityContent(@PathVariable("id") Long id);

}
