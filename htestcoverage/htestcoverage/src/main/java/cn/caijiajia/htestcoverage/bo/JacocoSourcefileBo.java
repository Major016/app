package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco JacocoSourcefileBo bo
 * @date 2020-09-10 16:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoSourcefileBo {

    private List<JacocoLineBo> line;

    private String name;

    private List<JacocoCounterBo> counter;


}
