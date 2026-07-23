package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestcoverage.bo.PipelineTrigger;
import cn.caijiajia.htestcoverage.common.enums.CodeEnum;
import cn.caijiajia.htestcoverage.common.req.IncrementalCoverageReq;
import cn.caijiajia.htestcoverage.common.req.QueryIncrementalDetailReq;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.common.resp.IncrementalReportResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class IncrementalForwardService {
    @Autowired
    BettercdsService bettercdsService;

    @Autowired
    HttpClientTemplate httpClientTemplate;

    private static String GIT_URL = "http://gitlab.caijj.net/";

    //prod调用到sit环境，需要注册通过商户网管走回测试环境
    public static final String INCREMENTAL_COVERAGE_URL = "http://openapi.sit.lattebank.com/htestcoverage/incrementalCoverage";
    public static final String INCREMENTAL_COVERAGE_GENERATE = INCREMENTAL_COVERAGE_URL.concat("/generate?r_c=HTESTCOVERAGE");
    public static final String INCREMENTAL_COVERAGE_LIST = INCREMENTAL_COVERAGE_URL.concat("/list?r_c=HTESTCOVERAGE");


    public CommonResp generate(IncrementalCoverageReq req) {
        //默认使用已部署的最新
        for (IncrementalCoverageReq.AppIncrementalItem app : req.getAppIncrementalItemList()) {
            //查询bettercds获得当前应用的信息pipelineHistory
            if (app.getAppName() != null && !StringUtils.isEmpty(app.getAppName())) {
                List<PipelineHistoryResp> pipeLineHistory = bettercdsService.queryAppDeploymentHistory(app.getAppName(), "sit", null);
                //获得部署记录
                for (PipelineHistoryResp pipeRecord : pipeLineHistory) {
                    //寻找sit环境下的第一条记录，排除微环境
                    if (!pipeRecord.getCode().endsWith("-sit")) continue;
                    if (("SUCCESS").equals(pipeRecord.getDeployResult()) && ("FINISHED").equals(pipeRecord.getDeployState())) {
                        try {
                            PipelineTrigger trigger = convertJsonToTriggerArgs(pipeLineHistory.get(0).getTriggerArgs());
                            app.setVersion(trigger.getProductVersion());
                            app.setGitTags(trigger.getReleaseTag());
                            app.setGitUrl(GIT_URL.concat(trigger.getRepo()));
                            //如果前端未传入需求信息，从部署记录获取
                            if (req.getJiraRequest() == null) {
                                req.setJiraRequest(pipeRecord.getProductDesc());
                            }
                            req.setCreatedBy(ParameterThreadLocal.getName());
                            log.info("[增量覆盖率]转发sit环境生成增量覆盖率测试报告{}", req.toString());
                            //调用sit环境进行增量覆盖率异步统计
                            String requestJson = JSON.toJSONString(req);
                            ParameterThreadLocal.setRequestChannel(null);
                            String result = httpClientTemplate.doPostJson(INCREMENTAL_COVERAGE_GENERATE, requestJson, null, null);
                            if (StringUtils.isNotBlank(result)) {
                                return CommonResp.success("调用sit环境进行增量覆盖率报告生成, result: " + result);
                            }
                        } catch (Exception e) {
                            log.error("[增量覆盖率]参数解析错误:{}", app.getAppName(), e);
                            return CommonResp.fail(CodeEnum.PARAM_INVALID, String.format("应用%s参数解析错误，请稍后重试", app.getAppName()));
                        }
                    } else {
                        return CommonResp.fail(CodeEnum.SERVICE_ERROR, String.format("应用%s当前状态无法进行覆盖率统计，请确认最新部署已经完成并正常启动", app.getAppName()));
                    }
                }
            }
        }
        return CommonResp.fail(CodeEnum.SERVICE_ERROR, "未成功启动覆盖率查询，无法获取有效部署信息");
    }

    private PipelineTrigger convertJsonToTriggerArgs(String jsonString) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(jsonString, PipelineTrigger.class);
    }

    public CommonResp<PageInfo<IncrementalReportResp>> queryList(QueryIncrementalDetailReq req) {
        String result = httpClientTemplate.doPostJson(INCREMENTAL_COVERAGE_LIST, JSON.toJSONString(req), null, null);
        CommonResp<PageInfo<IncrementalReportResp>> response = JSON.parseObject(
                result,
                new TypeReference<CommonResp<PageInfo<IncrementalReportResp>>>() {
                });
        return response;
    }
}