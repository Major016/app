package cn.caijiajia.htestauto.dto.enums;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

/**
 * @author chenxiao
 * @date 2024/4/30
 */
public enum TestEntityTypeEnum {

    API(1, "API", "测试对象为接口"),
    WEB(2, "WEB", "测试对象为WEBUI"),
    //DBS(3, "JOB", "测试对象为JOB"),
    JOB(3, "JOB", "测试对象为JOB"),
    DATA(4, "DATA", "测试对象DATA"),
    APP(5, "APP", "测试对象APP"),
    ;

    TestEntityTypeEnum(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    private Integer code;
    private String name;
    private String description;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static Set<Integer> getEntityTypeCodeSet(){
        Set<Integer> result=new HashSet<>();
        result.add(WEB.getCode());
        result.add(JOB.getCode());
        result.add(DATA.getCode());
        return result;
    }
}
