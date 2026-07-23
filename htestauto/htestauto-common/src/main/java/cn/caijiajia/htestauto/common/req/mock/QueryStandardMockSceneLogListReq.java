package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.PageSortBaseQuery;
import io.swagger.models.auth.In;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryStandardMockSceneLogListReq extends PageSortBaseQuery {
    /**
     * 场景ID
     */
    private Long sceneId;
    /**
     * 应用ID
     */
    private Long interfaceId;

    private String isCurScene;
}
