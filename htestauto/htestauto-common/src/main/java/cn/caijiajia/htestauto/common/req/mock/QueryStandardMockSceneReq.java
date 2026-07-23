package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.PageSortBaseQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryStandardMockSceneReq extends PageSortBaseQuery {

    private List<Long> ids;
    /**
     * 接口名称
     */
    private String scene;
    /**
     * 应用ID
     */
    private Long interfaceId;
    /**
     * mock开关：1-开启，0-关闭
     */
    private String switchFlag;
    /**
     * 接口来源，0:API平台|1:其他
     */
    private String source;
    /**
     * 被测对象ID，如：apicenter平台apiId
     */
    private String entityId;

    /**
     * 负责人中文名
     */
    private String owner;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 状态码
     */
    private Integer statusCode;

    /**
     * 环境dev, sit
     */
    private String env;

    public String[] getSwitchFlag() {
        if (switchFlag == null) {
            return null;
        }
        return switchFlag.split(",");
    }

    public String[] getSource() {
        if (source == null) {
            return null;
        }
        return source.split(",");
    }
}
