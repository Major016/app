package cn.caijiajia.htestauto.dto.enums;

import java.util.HashSet;
import java.util.Set;

/**
 * @author chenxiao
 * @date 2024/2/20
 *
 * case_info表EntityType:被测对象类型：1-接口,  2-WEB端UI，3-数据库,
 * testEntity的类型：1-API、2-WEB、3-DBS、4-APP
 */
public enum EntityTypeEnum {

    API(1, "API", "接口"),
    WEB(2, "WEB", "测试对象为WEBUI"),

    //DB(3, "DB", "测试对象为数据库"),
    JOB(3, "JOB", "测试对象为JOB"),
    DATA(4, "DATA", "测试对象为DATA"),
    APP(5, "APP", "测试对象APP"),
    ;

    private Integer code;
    private String name;

    private String description;

    EntityTypeEnum(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public static Set<Integer> getWebTypeCode(){

        Set<Integer> result=new HashSet<>();
        result.add(WEB.getCode());
        result.add(JOB.getCode());
        result.add(DATA.getCode());
        return result;
    }


    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
