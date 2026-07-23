package cn.caijiajia.htestcoverage.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码的枚举
 *
 * @author yaojunguang
 */

@AllArgsConstructor
@Getter
public enum CodeEnum {

    //
    SUCCESS(200, "success"),

    //#region 业务侧的错误
    PARAM_INVALID(100, "参数错误"),
    PARAM_CHECK_ERROR(101, "参数校验错误 自定义文案"),
    DUPLICATE(102, "重复请求"),
    GET_LOCK_FAILED(103, "获取分布式锁失败，"),
    SERVICE_ERROR(500, "服务端异常"),
    //#endregion

    //#region 网关侧的错误处理
    TOO_MANY_REQUEST(1000, "请求被限流"),
    TOKEN_NEED(1001, "需要登录才能访问"),
    TOKEN_INVALID(1002, "token不正确"),
    SIGN_ERROR(1003, "参数签名校验出错"),
    DECRYPT_ERROR(1004, "数据解密异常"),
    REQUEST_TIME_OUT(1005, "下游服务响应超时");
    //#endregion


    private final int code;

    private final String msg;

    public static CodeEnum of(Integer code) {
        return EnumUtil.of(code, CodeEnum.class, CodeEnum::getCode);
    }
}
