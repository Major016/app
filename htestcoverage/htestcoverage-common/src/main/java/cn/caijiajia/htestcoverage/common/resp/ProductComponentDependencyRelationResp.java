package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductComponentDependencyRelationResp {

    /**
     * 自定义组件Pom版本
     */
    private String customVersion;

    /**
     * 灰度组件Pom版本
     */
    private String grayVersion;


    /**
     * 发布组件Pom版本
     */
    private String releaseVersion;

    private Boolean custom;

    private Boolean gray;

    private Boolean releaseRollBack;
}
