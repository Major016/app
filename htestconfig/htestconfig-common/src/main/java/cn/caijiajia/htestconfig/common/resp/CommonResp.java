package cn.caijiajia.htestconfig.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenjincheng
 * @date 2025/08/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonResp<T> {

    private Integer code;

    private String message;

    private T data;
}
