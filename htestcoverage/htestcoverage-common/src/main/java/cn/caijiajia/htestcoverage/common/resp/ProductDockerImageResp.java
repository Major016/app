package cn.caijiajia.htestcoverage.common.resp;

import cn.caijiajia.htestcoverage.common.enums.ImageRegistryProviderEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author weiwenzhe
 * @date 2022/11/19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductDockerImageResp {
    private Long id;
    private Long productId;
    private String appName;
    private String env;
    private String version;
    private String host;
    private String path;
    private ImageRegistryProviderEnum registryProvider;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
