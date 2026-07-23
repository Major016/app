package cn.caijiajia.htestauto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/26 16:42
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FuncReturnValue {

    /** 0-成功，1-出错 */
    private Integer code;

    /**  */
    private List<String> returnValues = Collections.emptyList();

    private Object returnValue;

}
