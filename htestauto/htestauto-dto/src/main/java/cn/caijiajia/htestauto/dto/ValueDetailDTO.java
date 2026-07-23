package cn.caijiajia.htestauto.dto;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
@Data
public class ValueDetailDTO {

    /** 唯一key，根据{id}_{type}_{level}计算出md5 */
    private String uniKey;

    /** 变量ID、函数ID、数据源ID、用例传值ID */
    private String id;

    /** 类型
     * @see ValueDetailTypeEnum
     * */
    private String type;

    /** 名称
     * type=常值，则name=填写的常量值
     * type=变量，则name=变量名
     * type=函数，则name=函数名
     * type=数据源，则name=自定义的SQL脚本
     * type=用例传值，则name=传值名
     * */
    private String name;

    private Map<String,String> paramMap;

    private String fromName;

    /** 来源ID
     * type=请求参数，则fromId=参数key
     * type=应答参数，则fromId=参数key
     * */
    private String fromId;

    /** type=请求参数或者应答参数
     * source=用例ID
     * */
    private String source;

    /** 预留字段 */
    private String extra;

    /** 环境 */
    private String env;

    private List<ValueDetailDTO> children;
}
