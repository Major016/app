package cn.caijiajia.htestcoverage.controller;


import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.htestcoverage.bo.PodBo;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.git.GitHelper;
import cn.caijiajia.htestcoverage.service.BettercdsService;
import cn.caijiajia.htestcoverage.service.GeneralService;
import cn.caijiajia.htestcoverage.service.IncrementalCoverageService;
import cn.caijiajia.htestcoverage.service.TestService;
import org.eclipse.jgit.api.Git;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/test/")
public class testController {
    @Autowired
    TestService testService;

    @Autowired
    BettercdsService bettercdsService;

    @Autowired
    OssService ossService;

    @Autowired
    GeneralService generalService;

    @Autowired
    IncrementalCoverageService incrementalCoverageService;

    @RequestMapping("/feign")
    public void uploadOssTest(@RequestParam String appname, @RequestParam String env) {
        testService.feignCall(appname, env);
    }

    @RequestMapping("/deleteOss")
    public void deleteOss(@RequestParam String appName, @RequestParam String env) {
        ossService.delete("lattebank-htestcoverage-sit", "exec/tdcore/10022/jacoco.exec");
    }


    @RequestMapping("/copyOss")
    public void copyOss(@RequestParam String targetKey) {
        generalService.copyJacocoResource(targetKey);
    }

    @RequestMapping("/batchUpload")
    public void copyOss(@RequestParam Long requestId) {
        try {
            File dir = new File(String.format("/usr/local/coverage/report/%d/", requestId));
            incrementalCoverageService.batchUploadOss(dir, requestId);
        } catch (Exception e) {

        }
    }

    @GetMapping("/getPod")
    public List<PodBo> getPod(@RequestParam String appName, @RequestParam String cluster) {
        return bettercdsService.getPodInfo(appName, cluster);
    }

    @GetMapping("/runGitCommand")
    public CommonResp<String> runGitCommand(@RequestParam String gitPath, @RequestParam String command){
        String output = "";
        try{
            File gitfile = new File(gitPath);
            Git git = Git.open(gitfile);
            GitHelper gitHelper = new GitHelper();
            output = gitHelper.executeCommand(git, command);
        }catch (IOException e){
            e.printStackTrace();
            return  CommonResp.fail(300, e.getMessage());
        }
        return CommonResp.success("output:"+output);
    }


}
