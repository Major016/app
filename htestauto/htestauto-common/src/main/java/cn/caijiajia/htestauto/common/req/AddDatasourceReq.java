package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class AddDatasourceReq {

    /** 数据库名 */
    private String name;

    /** 应用 */
    private String app;

    /** 是否有效
     * @see cn.caijiajia.htestauto.dto.enums.StatusEnum
     * */
    private Integer status;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.DatasourceTypeEum
     * */
    private String type = "mysql";

}
