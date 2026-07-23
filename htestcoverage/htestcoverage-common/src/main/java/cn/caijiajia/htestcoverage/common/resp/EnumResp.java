package cn.caijiajia.htestcoverage.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liyuhong
 * @description: 用于返回枚举类型
 * @date 2020-04-03 10:32
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnumResp {
    private String label;
    private String value;
}
