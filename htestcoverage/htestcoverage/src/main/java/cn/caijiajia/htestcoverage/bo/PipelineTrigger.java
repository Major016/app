package cn.caijiajia.htestcoverage.bo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PipelineTrigger {
    @JsonProperty("releaseTag")
    private String releaseTag;

    @JsonProperty("dependencyCheck")
    private String dependencyCheck;

    @JsonProperty("repo")
    private String repo;

    @JsonProperty("deployCluster")
    private String deployCluster;

    @JsonProperty("deployDesc")
    private String deployDesc;

    @JsonProperty("mavenCache")
    private String mavenCache;

    @JsonProperty("productVersion")
    private String productVersion;

    @JsonProperty("componentDepVersionType")
    private String componentDepVersionType;

    @JsonProperty("tagType")
    private String tagType;

    @JsonProperty("weChatRobotId")
    private String weChatRobotId;

    @JsonProperty("springbootArchVersion")
    private String springbootArchVersion;

    @JsonProperty("sonarSwitch")
    private String sonarSwitch;

    @JsonProperty("ignoreGray")
    private String ignoreGray;

    @JsonProperty("utTool")
    private String utTool;

    @JsonProperty("watchLogTime")
    private String watchLogTime;

    @JsonProperty("testSuiteId")
    private String testSuiteId;

    @JsonProperty("tags")
    private String tags;

    @JsonProperty("watchRatio")
    private String watchRatio;

    @JsonProperty("deployGroup")
    private String deployGroup;

    @JsonProperty("dockerfilePath")
    private String dockerfilePath;

    @JsonProperty("parallelForCluster")
    private String parallelForCluster;

    @JsonProperty("dockerfileRepo")
    private String dockerfileRepo;

    @JsonProperty("slaveType")
    private String slaveType;

    @JsonProperty("pudaoImageSyncMode")
    private String pudaoImageSyncMode;

    @JsonProperty("artifactDir")
    private String artifactDir;
}
