package cn.caijiajia.htestconfig.service;


import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.jiraproxy.common.issue.JiraIssueResp;
import cn.caijiajia.jiraproxy.feignclient.JiraIssuesFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class JiraIssuesService {

    @Autowired
    private JiraIssuesFeignClient jiraIssuesFeignClient;
    private static final String JQL = "project=DR AND type=设计";
    private static final String JQL_REQ = "project=REQ AND type=需求";
    private static final String DR_PREFIX = "DR";
    private static final String REQ_PREFIX = "REQ";
    private static final String FIELDS = "fields";
    private static final String SUMMARY = "summary";

    public JiraIssueResp getJiraDr() {
        return jiraIssuesFeignClient.search(JQL, null, null, null, null, null);
    }

    public JiraIssueResp getJiraReq() {
        return jiraIssuesFeignClient.search(JQL_REQ, null, null, null, null, null);
    }

    public void checkJiraDr(String dr) {
        if (dr == null || !dr.startsWith(DR_PREFIX)) {
            throw new HTestConfigException("请输入正确的DR设计，DR-XXX");
        }
        if (EnvUtil.isLocal() || EnvUtil.isDev() || EnvUtil.isSit()) {
            return;
        }
        JSONObject issue = null;
        try {
            issue = jiraIssuesFeignClient.getIssue(dr, null, null, null);
        } catch (Exception e) {
            log.info("获取DR信息失败。{}", dr, e);
        }
        if (issue == null) {
            throw new HTestConfigException(String.format("%s不存在", dr));
        }
    }
    public String getJiraDrName(String dr) {
        if (StringUtils.isNotEmpty(dr)) {
            if (EnvUtil.isLocal() || EnvUtil.isDev() || EnvUtil.isSit()) {
                return dr;
            }
            try {
                JSONObject issue = jiraIssuesFeignClient.getIssue(dr, SUMMARY, null, null);
                if (issue != null) {
                    JSONObject jsonObject = JSON.parseObject(issue.getString(FIELDS));
                    if (jsonObject != null) {
                        return jsonObject.getString(SUMMARY);
                    }
                }
            } catch (Exception e) {
                log.info("获取DR信息失败。{}", dr, e);
            }
        }
        return null;
    }

    public void checkJiraReq(String req) {
        if (req == null || !req.startsWith(REQ_PREFIX)) {
            throw new HTestConfigException("请输入正确的REQ需求，REQ-XXX");
        }
        if (EnvUtil.isLocal() || EnvUtil.isDev() || EnvUtil.isSit()) {
            return;
        }
        JSONObject issue = null;
        try {
            issue = jiraIssuesFeignClient.getIssue(req, null, null, null);
        } catch (Exception e) {
            log.info("获取REQ信息失败。{}", req, e);
        }
        if (issue == null) {
            throw new HTestConfigException(String.format("%s不存在", req));
        }
    }

    public String getJiraReqName(String req) {
        if (StringUtils.isNotEmpty(req)) {
            if (EnvUtil.isLocal() || EnvUtil.isDev() || EnvUtil.isSit()) {
                return req;
            }
            try {
                JSONObject issue = jiraIssuesFeignClient.getIssue(req, SUMMARY, null, null);
                if (issue != null) {
                    JSONObject jsonObject = JSON.parseObject(issue.getString(FIELDS));
                    if (jsonObject != null) {
                        return jsonObject.getString(SUMMARY);
                    }
                }
            } catch (Exception e) {
                log.info("获取REQ信息失败。{}", req, e);
            }
        }
        return null;
    }

}
