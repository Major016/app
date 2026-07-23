package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ProductMiniProgramDetailResp {

    private Long id;

    /**
     * 应用名
     */
    private String appName;

    /**
     * 制品号
     */
    private Long version;

    /**
     * 环境
     */
    private String env;

    /**
     * 小程序应用
     */
    private String type;

    /**
     * 二维码
     */
    private String qrcode;

    /**
     * 微信ci机器人id
     */
    private String robotId;

    /**
     * 二维码最后刷新时间
     */
    private LocalDateTime lastRefresh;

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
