package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/12 18:02
 **/

@Data
public class EditSubFuncReq {

    private Long id;


    /** 函数名,唯一  */
    private String functionName;

    /** 函数功能说明 */
    private String name;

    /** 状态。1-启用,0-停用 */
    private Integer status;

    /** 参数个数 */
    private Integer paramNum;

    /** 参数列表 */
    private String paramList;

    /** 代码的import */
    private String header;

    private String codeDetail;

    /** 函数功能描述 */
    private String description;

    /** 负责人 */
    private String owner;

}
