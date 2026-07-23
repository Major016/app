package cn.caijiajia.htestconfig.common.req;

import lombok.Data;

@Data
public class PageBaseQuery {

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
