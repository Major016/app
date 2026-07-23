package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SchemaInfo {

    private String key;

    @Builder.Default
    private String name ="ROOT";

    private String description = "根节点";
    /**
     * - object
     * - array
     * - xx
     */
    private String type;
    /**
     * 参数列表
     */
    private List<NestedParameter> parameters = new ArrayList<>();
}
