package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.htestcoverage.domain.ApplicationDeploymentInfo;

import java.util.List;
import java.util.Map;

/**
 * @author liyuhong
 * @description: 应用当前部署信息serviceø
 * @date 2020-07-10 14:28
 **/
public interface ApplicationDeploymentInfoService {
    /**
     * 查询应用某节点的部署信息
     *
     * @param appName
     * @param env
     * @param cluster
     * @param group
     * @return
     */
    ApplicationDeploymentInfo findApplicationDeploymentInfo(String appName, String env, String cluster, String group);

    /**
     * 初始化应用当前节点的部署信息
     *
     * @param applicationDeploymentInfo
     */
    void saveOrUpdateDeploymentInfo(ApplicationDeploymentInfo applicationDeploymentInfo);

    /**
     * 更新应用部署信息（非组部署方式）
     *
     * @param applicationDeploymentInfo
     */
    void saveOrUpdateDeploymentInfoWithoutGroup(ApplicationDeploymentInfo applicationDeploymentInfo);

    /**
     * 获取应用部署信息
     *
     * @param appName
     * @param env
     * @return
     */
    ApplicationDeploymentInfo getApplicationDeploymentInfo(String appName, String env);

    /**
     * 查询应用的部署节点信息
     *
     * @return
     */
    List<ApplicationDeploymentInfo> findApplicationDeploymentInfos(String appName, String env, String cluster, String group);

    /**
     * 查询应用最新的一次部署版本的信息
     *
     * @param appName
     * @param env
     * @return
     */
    PipelineHistoryResp selectLatestDeploymentInfo(String appName, String env);

    List<ApplicationDeploymentInfo> selectLatestDeploymentInfos(List<String> appNames, String env);

    ApplicationDeploymentInfo getApplicationDeploymentInfoMaxProduct(String appName, String env);

    List<String> getDeployedApps(String env, String appType);

    Map<String, List<String>> geAppVersions(String env, String appName);

    /**
     * 更新或初始化应用非集群部署信息
     *
     * @param applicationDeploymentInfo
     */
    void saveOrUpdateDeploymentInfoWithoutOc(ApplicationDeploymentInfo applicationDeploymentInfo);
}
