package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.bettercds.common.resp.PodResp;
import cn.caijiajia.bettercds.common.resp.ProductResp;
import cn.caijiajia.htestcoverage.acl.bettercds.impl.BettercdsFeign;
import cn.caijiajia.htestcoverage.bo.PodBo;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BettercdsService {
    @Autowired
    BettercdsFeign bettercdsFeign;

    public List<PipelineHistoryResp> queryAppDeploymentHistory2(String appName, String env, String code) {
        String jsonString1 = "{\"code\":\"tdplus-springboot-sit\",\"deployDesc\":\"10698\",\"deployJenkinsBuildNum\":10797,\"deployResult\":\"SUCCESS\",\"deployState\":\"FINISHED\",\"deploymentPipelineCode\":\"tdplus-sit-deploy_prod\",\"durationInMillis\":913530,\"env\":\"sit\",\"id\":\"10710\",\"pipelineManualPointResp\":{\"name\":\"手工冒烟\",\"need\":true,\"nextStatus\":\"manualSmokeTesting\"},\"pipelineTemplateCode\":\"springboot-sit\",\"pipelineTemplateVer\":91,\"pipelineType\":\"stage_sit\",\"productDesc\":\"feat(REQ-27138): 快手账户绑定优化fix\",\"productId\":259984,\"productVersion\":\"10772\",\"result\":\"SUCCESS\",\"startTime\":\"2024-05-20 16:06:30\",\"state\":\"FINISHED\",\"triggerArgs\":\"{\\\"releaseTag\\\":\\\"tdplus@release@10702\\\",\\\"dependencyCheck\\\":\\\"true\\\",\\\"repo\\\":\\\"yanfaerbu/xianshanghuoke/tdplus\\\",\\\"deployCluster\\\":\\\"[{\\\\\\\"clusterType\\\\\\\":\\\\\\\"ack\\\\\\\",\\\\\\\"createdAt\\\\\\\":1637126998000,\\\\\\\"envName\\\\\\\":\\\\\\\"sit\\\\\\\",\\\\\\\"envType\\\\\\\":\\\\\\\"sit\\\\\\\",\\\\\\\"id\\\\\\\":10,\\\\\\\"name\\\\\\\":\\\\\\\"ali_bj_sit_03\\\\\\\",\\\\\\\"openshiftUrl\\\\\\\":\\\\\\\"http://openapi.sit.lattebank.com/bettercds/proxy/ack03/\\\\\\\",\\\\\\\"title\\\\\\\":\\\\\\\"阿里云测试环境03集群\\\\\\\\n\\\\\\\",\\\\\\\"updatedAt\\\\\\\":1637126998000,\\\\\\\"vpcName\\\\\\\":\\\\\\\"ali\\\\\\\"}]\\\",\\\"deployDesc\\\":\\\"10698\\\",\\\"mavenCache\\\":\\\"false\\\",\\\"productVersion\\\":\\\"10772\\\",\\\"componentDepVersionType\\\":\\\"INCREMENT\\\",\\\"tagType\\\":\\\"featureTag\\\",\\\"weChatRobotId\\\":\\\"13\\\",\\\"springbootArchVersion\\\":\\\"arch-v2\\\",\\\"sonarSwitch\\\":\\\"true\\\",\\\"ignoreGray\\\":\\\"false\\\",\\\"utTool\\\":\\\"cobertura\\\",\\\"watchLogTime\\\":\\\"0\\\",\\\"testSuiteId\\\":\\\"[]\\\",\\\"tags\\\":\\\"tdplus@feature/account-agent-bind-v1.0@10698\\\",\\\"watchRatio\\\":\\\"10\\\",\\\"deployGroup\\\":\\\"ALL\\\",\\\"dockerfilePath\\\":\\\"/\\\",\\\"parallelForCluster\\\":\\\"true\\\",\\\"dockerfileRepo\\\":\\\"http://gitlab.caijj.net/JiShuBaoZhang/KaiFaYunWei/dockerfile/cds-boot.git\\\",\\\"slaveType\\\":\\\"jenkins-slave-kaniko-ecs\\\",\\\"pudaoImageSyncMode\\\":\\\"docker\\\",\\\"artifactDir\\\":\\\"**/target/${APP_NAME}-${PROJECT_RELEASE_VERSION}.${PROJECT_PACKAGING}\\\"}\",\"triggerBy\":\"朱浩宇\"}";
        String jsonString2 = "{\n" +
                "        \"code\": \"tdplus-springboot-sit\",\n" +
                "        \"deployDesc\": \"10690&10697\",\n" +
                "        \"deployJenkinsBuildNum\": 10796,\n" +
                "        \"deployResult\": \"SUCCESS\",\n" +
                "        \"deployState\": \"FINISHED\",\n" +
                "        \"deploymentPipelineCode\": \"tdplus-sit-deploy_prod\",\n" +
                "        \"durationInMillis\": 849822,\n" +
                "        \"env\": \"sit\",\n" +
                "        \"id\": \"10709\",\n" +
                "        \"pipelineManualPointResp\": {\n" +
                "            \"name\": \"手工冒烟\",\n" +
                "            \"need\": true,\n" +
                "            \"nextStatus\": \"manualSmokeTesting\"\n" +
                "        },\n" +
                "        \"pipelineTemplateCode\": \"springboot-sit\",\n" +
                "        \"pipelineTemplateVer\": 91,\n" +
                "        \"pipelineType\": \"stage_sit\",\n" +
                "        \"productDesc\": \"feat(REQ-27138): 账户绑定优化fix\",\n" +
                "        \"productId\": 259892,\n" +
                "        \"productVersion\": \"10771\",\n" +
                "        \"result\": \"SUCCESS\",\n" +
                "        \"startTime\": \"2024-05-20 11:34:57\",\n" +
                "        \"state\": \"FINISHED\",\n" +
                "        \"triggerArgs\": \"{\\\"releaseTag\\\":\\\"tdplus@release@10701\\\",\\\"dependencyCheck\\\":\\\"true\\\",\\\"repo\\\":\\\"yanfaerbu/xianshanghuoke/tdplus\\\",\\\"deployCluster\\\":\\\"[{\\\\\\\"clusterType\\\\\\\":\\\\\\\"ack\\\\\\\",\\\\\\\"createdAt\\\\\\\":1637126998000,\\\\\\\"envName\\\\\\\":\\\\\\\"sit\\\\\\\",\\\\\\\"envType\\\\\\\":\\\\\\\"sit\\\\\\\",\\\\\\\"id\\\\\\\":10,\\\\\\\"name\\\\\\\":\\\\\\\"ali_bj_sit_03\\\\\\\",\\\\\\\"openshiftUrl\\\\\\\":\\\\\\\"http://openapi.sit.lattebank.com/bettercds/proxy/ack03/\\\\\\\",\\\\\\\"title\\\\\\\":\\\\\\\"阿里云测试环境03集群\\\\\\\\n\\\\\\\",\\\\\\\"updatedAt\\\\\\\":1637126998000,\\\\\\\"vpcName\\\\\\\":\\\\\\\"ali\\\\\\\"}]\\\",\\\"deployDesc\\\":\\\"10690&10697\\\",\\\"mavenCache\\\":\\\"false\\\",\\\"productVersion\\\":\\\"10771\\\",\\\"componentDepVersionType\\\":\\\"INCREMENT\\\",\\\"tagType\\\":\\\"featureTag\\\",\\\"weChatRobotId\\\":\\\"21\\\",\\\"springbootArchVersion\\\":\\\"arch-v2\\\",\\\"sonarSwitch\\\":\\\"true\\\",\\\"ignoreGray\\\":\\\"false\\\",\\\"utTool\\\":\\\"cobertura\\\",\\\"watchLogTime\\\":\\\"0\\\",\\\"testSuiteId\\\":\\\"[]\\\",\\\"tags\\\":\\\"tdplus@feature/dhy-kuaishou-dmp-2-27249@10690,tdplus@feature/account-agent-bind-v1.0@10697\\\",\\\"watchRatio\\\":\\\"10\\\",\\\"deployGroup\\\":\\\"ALL\\\",\\\"dockerfilePath\\\":\\\"/\\\",\\\"parallelForCluster\\\":\\\"true\\\",\\\"dockerfileRepo\\\":\\\"http://gitlab.caijj.net/JiShuBaoZhang/KaiFaYunWei/dockerfile/cds-boot.git\\\",\\\"slaveType\\\":\\\"jenkins-slave-kaniko-ecs\\\",\\\"pudaoImageSyncMode\\\":\\\"docker\\\",\\\"artifactDir\\\":\\\"**/target/${APP_NAME}-${PROJECT_RELEASE_VERSION}.${PROJECT_PACKAGING}\\\"}\",\n" +
                "        \"triggerBy\": \"朱浩宇\"\n" +
                "    }";
        Gson gson = new Gson();
        PipelineHistoryResp pipelineHistoryResp1 = gson.fromJson(jsonString1, PipelineHistoryResp.class);
        PipelineHistoryResp pipelineHistoryResp2 = gson.fromJson(jsonString2, PipelineHistoryResp.class);
        List<PipelineHistoryResp> resp = new ArrayList<>();
        resp.add(pipelineHistoryResp1);
        resp.add(pipelineHistoryResp2);
        return resp;
    }

    public List<PipelineHistoryResp> queryAppDeploymentHistory(String appName, String env, String code) {
        return bettercdsFeign.getPipelineHistory(appName, env, code);
    }


    public List<PodBo> getPodInfo(String appName, String cluster) {
        List<PodResp> pods = bettercdsFeign.getDeploymentPodInfo(cluster, appName, "a");
        List<PodBo> podBos = new ArrayList<>();
        if (null != pods && !pods.isEmpty()) {
            for (PodResp pod : pods) {
                String podName = pod.getName();
                PodBo podbo = bettercdsFeign.getPod(cluster, appName, podName);
                if (null != podbo)
                    podBos.add(podbo);
            }
        }
        return podBos;
    }

    public Integer getAppVersion(String appName, String cluster) {
        Integer productVersion;
        List<PodResp> pods = bettercdsFeign.getDeploymentPodInfo(cluster, appName, "a");
        productVersion = Integer.valueOf(pods.get(0).getImageVersion());
        return productVersion;
    }


    public List<ProductResp> queryLatestDeploymentInfo(String appName, String env) {
        return bettercdsFeign.getAppDeployedProduct(env, appName);
    }
}
