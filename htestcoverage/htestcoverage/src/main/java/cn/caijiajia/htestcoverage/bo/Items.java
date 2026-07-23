package cn.caijiajia.htestcoverage.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: openShift items 没有所有信息都反序列化仅将取需要的信息
 * @date 2020-06-17 11:41
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Items {

    private Metadata metadata;

    private Status status;

}
