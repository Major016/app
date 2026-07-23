package cn.caijiajia.htestauto.dto.api;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class CookieParameter extends Parameter {

    @Builder.Default
    private String in = "cookie";
}
