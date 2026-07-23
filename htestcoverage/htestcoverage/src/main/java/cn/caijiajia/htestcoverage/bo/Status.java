package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: openShift status (没有所有信息都反序列化仅将取需要的信息)
 * @date 2020-06-17 18:10
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Status {

    /**
     * eg: Running/Succeeded/Failed
     */
    private String phase;

    private String hostIP;

    private String podIP;

    /**
     * eg: 2020-06-17T03:18:52Z
     */
    private String startTime;

    /**
     * eg: Burstable(Running时)/BestEffort(Succeeded/Failed时)
     */
    private String qosClass;
//
//    private List<Conditions> conditions;
//
//    private List<ContainerStatus> containerStatuses;
    //private Object containerStatuses;
    //private Object initContainerStatuses;
}
