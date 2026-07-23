package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 制品扩展信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductExtInfoResp {

    /**
     * 主键
     */
    private Long id;

    /**
     * 制品版本
     */
    private Integer productVersion;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 环境
     */
    private String env;

    /**
     * 扩展信息类型
     */
    private String extType;

    /**
     * 扩展信息内容
     */
    private String extContent;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
