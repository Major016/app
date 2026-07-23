package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco class bo
 * @date 2020-09-10 17:19
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoClazzBo {

    private List<JacocoMethodBo> method;

    private String sourcefilename;

    private String name;

    private List<JacocoCounterBo> counter;
}
