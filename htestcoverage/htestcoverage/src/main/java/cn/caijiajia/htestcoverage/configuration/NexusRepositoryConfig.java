package cn.caijiajia.htestcoverage.configuration;

import lombok.Data;

/**
 * @author weiwenzhe
 * @description nexus制品仓库参数配置
 * @date 2020/5/26
 */
@Data
public class NexusRepositoryConfig {
    /**
     * 仓库根目录
     */
    private String rootPath;
    /**
     * 制品前缀
     */
    private String packageType;


    /**
     * 仓库
     */
    private String repository;
}
