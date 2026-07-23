package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco package bo
 * @date 2020-09-10 16:44
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoPackageBo {

    private String name;

    private List<JacocoCounterBo> counter;

    private List<JacocoClazzBo> clazz;

    private List<JacocoSourcefileBo> sourcefile;

}
