package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 15:52
 **/

@Data
public class ValueDetailResultDTO {
    private String id;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum
     * */
    private String type;

    /** 类型=前置动作
     * name={前置动作名称}.{参数名}
     * */
    private String name;

    //记录数据源参数解析的 key和value 【name:paramKey】
    private Map<String,String> paramMap;

    private String fromName;

    private String fromId;

    /** type=请求参数或者应答参数
     * source=用例ID
     * */
    private String source;

    private Object actualValue;

    /** 预留字段 */
    private String extra;

    private String env;

    private List<ValueDetailResultDTO> children;
}
