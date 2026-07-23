package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liyuhong
 * @description: 查询openShift pod信息
 * @date 2020-06-17 18:03
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PodBo {
    /**
     * eg:PodList
     */
    private String kind;

    /**
     * eg:v1
     */
    private String apiVersion;

    private List<Items> items;
}
