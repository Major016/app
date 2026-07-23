package cn.caijiajia.htestauto.common.resp.mock;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/9 14:35
 **/
@Data
public class MockConfFunctionVO {

    private Long id;

    /** 函数名,唯一 */
    private String functionName;

    /** 函数功能说明 */
    private String name;

    /** 参数个数 */
    private Integer paramNum;

    /** 参数列表 */
    private String paramList;

    /** 函数带参数 */
    private String title;

    /** 函数带参数,title */
    private String func;

    /** 参数列表,paramList
     *  返回 map value为空字段不显示(mybatis默认:call-setters-on-nulls=false)
     */
    private LinkedHashMap<String,Object> paramMap=new LinkedHashMap<>();

    private String description;

    /** 详细代码 */
    private String codeDetail;


    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
