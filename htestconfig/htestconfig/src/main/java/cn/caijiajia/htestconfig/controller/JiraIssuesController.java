package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.service.JiraIssuesService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import cn.caijiajia.jiraproxy.common.issue.JiraIssueResp;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * Jira问题控制器
 */
@RestController
@RequestMapping("/jira/issues")
public class JiraIssuesController {

    @Resource
    private JiraIssuesService jiraIssuesService;

    /**
     * 获取Jira DR设计列表
     */
    @GetMapping("/dr")
    public CommonResp<JiraIssueResp> getJiraDr() {
        return CommonRespUtil.getSuccess(jiraIssuesService.getJiraDr());
    }

    /**
     * 获取Jira REQ需求列表
     */
    @GetMapping("/req")
    public CommonResp<JiraIssueResp> getJiraReq() {
        return CommonRespUtil.getSuccess(jiraIssuesService.getJiraReq());
    }

    /**
     * 检查Jira REQ是否存在
     */
    @GetMapping("/req/check/{req}")
    public CommonResp<String> checkJiraReq(@PathVariable String req) {
        jiraIssuesService.checkJiraReq(req);
        return CommonRespUtil.success("REQ验证成功");
    }

    /**
     * 获取Jira REQ名称
     */
    @GetMapping("/req/name/{req}")
    public CommonResp<String> getJiraReqName(@PathVariable String req) {
        return CommonRespUtil.getSuccess(jiraIssuesService.getJiraReqName(req));
    }
}
