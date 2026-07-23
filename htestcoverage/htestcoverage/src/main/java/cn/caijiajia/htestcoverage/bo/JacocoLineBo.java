package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: jacoco line bo
 * @date 2020-09-10 17:17
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoLineBo {
    private Integer nr;

    private Integer mb;

    private Integer ci;

    private Integer mi;

    private Integer cb;


}
