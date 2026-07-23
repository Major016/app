package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NestedParameter extends Parameter {

    /**
     * 子节点
     */
    private Boolean isRoot = false;
    private Boolean isItems = false;
    private List<NestedParameter> children;
}
