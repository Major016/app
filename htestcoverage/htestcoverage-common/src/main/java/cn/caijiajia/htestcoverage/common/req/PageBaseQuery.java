package cn.caijiajia.htestcoverage.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Data
public class PageBaseQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
