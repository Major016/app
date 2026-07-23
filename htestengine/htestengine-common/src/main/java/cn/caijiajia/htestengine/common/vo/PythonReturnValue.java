package cn.caijiajia.htestengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PythonReturnValue {

    /** 0-成功，1-出错 */
    private Integer code;

    /**  */
    private List<String> returnValues = Collections.emptyList();

    private Object returnValue;
}
