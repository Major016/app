package cn.caijiajia.htestcoverage.common.resp;

import cn.caijiajia.htestcoverage.common.enums.OssArtifactType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author weiwenzhe
 * @date 2022/5/30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OssArtifactResp {
    /**
     * 主键
     */
    private Long id;
    /**
     * 制品ID
     */
    private Long productId;
    /**
     * 应用名
     */
    private String appName;
    /**
     * 环境
     */
    private String env;
    /**
     * 制品版本
     */
    private Integer productVersion;
    /**
     * protocol
     */
    private String protocol;
    /**
     * bucket name
     */
    private String bucketName;
    /**
     * file key
     */
    private String fileKey;

    /**
     * 类型，FILE，PATH
     */
    private OssArtifactType type;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建人
     */
    private String updatedBy;

    /**
     * 文件大小
     */
    private Long size;
}
