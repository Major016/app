package cn.caijiajia.htestauto.enums;

import lombok.Getter;

@Getter
public enum MethodEnum {
    POST("POST"),
    GET("GET"),
    PUT("PUT"),
    DELETE("DELETE");

    private final String method;

    MethodEnum(String resp){
        this.method=resp;
    }

}
