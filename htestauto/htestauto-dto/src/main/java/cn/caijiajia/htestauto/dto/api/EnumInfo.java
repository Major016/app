package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnumInfo {

    private String key;
    private String value;
}
