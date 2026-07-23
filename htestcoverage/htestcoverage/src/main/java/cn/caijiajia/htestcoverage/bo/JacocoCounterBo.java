package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: jacoco counter bo
 * @date 2020-09-10 16:32
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JacocoCounterBo {
    /**
     * <counter type="INSTRUCTION" missed="15927" covered="795"/>
     * <counter type="BRANCH" missed="1927" covered="57"/>
     * <counter type="LINE" missed="1493" covered="170"/>
     * <counter type="COMPLEXITY" missed="1715" covered="88"/>
     * <counter type="METHOD" missed="730" covered="81"/>
     * <counter type="CLASS" missed="53" covered="13"/>
     */

    private Integer missed;

    private Integer covered;

    /**
     * INSTRUCTION,BRANCH,LINE,COMPLEXITY,METHOD,CLASS
     */
    private String type;
}
