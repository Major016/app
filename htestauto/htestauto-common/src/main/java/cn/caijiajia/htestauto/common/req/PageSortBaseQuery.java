package cn.caijiajia.htestauto.common.req;

import com.google.common.base.CaseFormat;
import lombok.Data;

/**
 * @author chenjincheng
 * @date 2025/4/2
 */
@Data
public class PageSortBaseQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
    /**
     * 排序字段
     */
    private String sortBy = "updatedAt";
    /**
     * 排序方式
     */
    private String direct = "DESC";

    public String getSortBy() {
        return CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, this.sortBy);
    }
}
