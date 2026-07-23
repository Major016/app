package cn.caijiajia.htestengine.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2025/7/24
 */
@Data
public class MockSceneSwitchReq {

    /** 场景ID */
    private Long sceneId;

    /** 开-1，关-0 */
    private Integer switchFlag;

    /** 应答Body */
    private String respBody;

    /** 更新人 */
    private String updatedBy;
}
