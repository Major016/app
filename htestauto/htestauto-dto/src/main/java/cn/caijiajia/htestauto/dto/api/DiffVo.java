package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 参数变更明细
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DiffVo {
    /**
     * 参数属性
     */
    private String attr;
    /**
     * 旧值
     */
    private Object oldValue;
    /**
     * 新值
     */
    private Object newValue;

}