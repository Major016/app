package cn.caijiajia.htestauto.common.req.mock;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MockRespInfoReq {
    /**
     * 应用名
     */
    private String appName;

    /**
     * 场景ID
     */
    private Long sceneId;

    /**
     * 日志ID
     */
    private Long logId;

    /**
     * 环境
     */
    private String env;

    /**
     * 请求体
     */
    private MockRespRequest mockRespRequest;

}
