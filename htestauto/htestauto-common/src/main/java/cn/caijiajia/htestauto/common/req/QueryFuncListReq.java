package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/8 17:30
 **/

@Data
public class QueryFuncListReq {


    private Long moduleId;

    /** 函数名，唯一  例如：getUuid*/
    private String name;

    /** 函数功能名，例如：获取UUID */
    private String functionName;

}
