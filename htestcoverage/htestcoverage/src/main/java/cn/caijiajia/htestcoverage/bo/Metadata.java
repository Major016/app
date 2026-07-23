package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: openShift metadata元数据 (没有所有信息都反序列化仅将取需要的信息)
 * @date 2020-06-17 11:32
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Metadata {

    /**
     * eg: "bettercds-a"/"bettercds-a-340-78pzf"
     */
    private String name;

    /**
     * eg: "bettercds-a-340-"
     */
    private String generateName;

    /**
     * eg: "bettercds"
     */
    private String namespace;

    /**
     * eg: "/api/v1/namespaces/bettercds/services/bettercds-a"
     */
    private String selfLink;

    /**
     * eg: "ffa95b7f-7fca-11ea-982c-00163e10bfcf"
     */
    private String uid;

    /**
     * eg: "53152005"
     */
    private String resourceVersion;

    /**
     * eg: "2020-04-16T10:14:03Z"
     */
    private String creationTimestamp;

//    private Labels labels;

}
