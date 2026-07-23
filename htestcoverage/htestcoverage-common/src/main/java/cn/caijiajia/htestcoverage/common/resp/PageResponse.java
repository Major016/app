package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: 通用response
 * @date 2020-04-03 10:15
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {
    /**
     * 总条数
     */
    private long total;


    /**
     * 数据对象
     */
    private List<T> data;
}