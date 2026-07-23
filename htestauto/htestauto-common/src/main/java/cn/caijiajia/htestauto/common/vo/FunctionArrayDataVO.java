package cn.caijiajia.htestauto.common.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/7/2 17:02
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunctionArrayDataVO {

    /** 函数名 */
    private String funcName;

    private String name;

    /** 参数个数 */
    private Integer paramNum;

    /** 函数 */
    private String func;

    /** 参数列表
     *  返回 map value为空字段不显示(mybatis默认:call-setters-on-nulls=false)
     */
    private LinkedHashMap<String,Object> paramMap=new LinkedHashMap<>();
}
