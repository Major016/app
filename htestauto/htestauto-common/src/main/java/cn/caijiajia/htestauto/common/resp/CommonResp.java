package cn.caijiajia.htestauto.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/2/21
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
