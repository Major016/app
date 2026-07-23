package cn.caijiajia.htestauto.common.resp;

import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.CaseDataSourceEnum;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/12/3 10:20
 **/
@Data
public class CaseInfoResp {

    //@NotNull(message = "id is Not null")
    private Long id;

    /** 名称 */
    private String name;

    /** 类型 */
    private Integer type;

    /** 状态：1-待维护, 2-已维护, 3-废弃 */
    private Integer status;

    /** 被测对象类型：1-接口, 2-数据库, 3-WEB端UI
     * */
    private Integer entityType;

    /** apiId或者数据库ID */
    private String entityId;

    /** 接口版本，例如：v1.0 */
    private String entityVersion;

    /** 被测对象所属应用 */
    private String entityApp;

    /** 参数key*/
    @NotNull(message = "paramKey is Not null")
    private String paramKey;

    /** 参数值*/
    private String paramValue;

    /** 值的类型
     * 1-常值
     * 2-复合型
     * 3-数据库用例
     * */
    private Integer valueType;

    /** 参数值详情 */
    private String valueDetail;

    /** 环境 */
    private String env;

    /** 参数来源，1-接口本身；2-请求入口
     * @see CaseDataSourceEnum
     * */
    private Integer source;

    /** 参数所处的位置。用于标记请求入口中的参数化数据
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String paramIn;


}
