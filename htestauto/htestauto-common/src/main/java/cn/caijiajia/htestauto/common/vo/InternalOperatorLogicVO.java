package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalOperatorLogicVO {

    private String symbol;

    private String name;

    private String description;
}
