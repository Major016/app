package cn.caijiajia.htestauto.common.req.mock;

import cn.caijiajia.htestauto.common.req.PageSortBaseQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class QueryStandardMockAppReq extends PageSortBaseQuery {
    /**
     * 项目名，标题
     */
    private String name;
    /**
     * 应用名
     */
    private List<String> appNameList;

    /**
     * 更新人中文名
     */
    private String updatedBy;

    /**
     * mock开关：1-开启，0-关闭
     */
    private String switchFlag;
    /**
     * 来源，0:应用中心|1:其他
     */
    private String source;

    /**
     * 环境标签,例如: DEV,SIT
     */
    @NotNull(message = "环境不能为空！")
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
