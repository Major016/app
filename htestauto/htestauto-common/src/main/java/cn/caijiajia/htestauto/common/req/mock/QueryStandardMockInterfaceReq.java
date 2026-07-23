package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.PageSortBaseQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryStandardMockInterfaceReq extends PageSortBaseQuery {
    /**
     * 接口名称
     */
    private String name;
    /**
     * 应用ID
     */
    private Long applicationId;
    /**
     * 接口url
     */
    private String url;
    /**
     * 接口请求方式
     */
    private String method;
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
     * 更新人中文名
     */
    private String updatedBy;

    /**
     * 环境标签,例如: DEV,SIT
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
