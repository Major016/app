package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco method bo
 * @date 2020-09-10 17:20
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoMethodBo {

    private Integer line;

    private String name;

    private List<JacocoCounterBo> counter;

    private String desc;
}
