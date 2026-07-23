package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.SetParamValueReq;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/20 17:21
 **/

@Data
public class SetMockParamValueReq {

    private Long sceneId;

    /** 环境 */
    private String env = "SIT";

    /** 参数key */
    private String paramKey;

    /** 参数值 */
    private String paramValue;

    /** 复合型参数的json格式 */
    private ValueDetailDTO valueDetail;

    /**
     * 父节点key
     */
    private String parentKey;
    /**
     * 添加item时的时间戳
     */
    private Long paramSeq;

}
