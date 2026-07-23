package cn.caijiajia.htestcoverage.common.resp;


import cn.caijiajia.htestcoverage.common.enums.CodeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

/**
 * 通用数据返回封装
 *
 * @author yaojunguang
 */
@Getter
public class CommonResp<T> {

    @ApiModelProperty(value = "执行结果的状态", required = true)
    public int code = CodeEnum.SUCCESS.getCode();

    @ApiModelProperty(value = "执行结果描述", required = true)
    public String message = "ok";

    @ApiModelProperty(value = "正常返回的数据体")
    public T data;

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> success() {
        return new CommonResp<>();
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> success(T data) {
        CommonResp<T> resp = new CommonResp<>();
        resp.data = data;
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> success(T data, String message) {
        CommonResp<T> resp = new CommonResp<>();
        resp.data = data;
        resp.message = message;
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> successMsg(String message) {
        CommonResp<T> resp = new CommonResp<>();
        resp.message = message;
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> fail() {
        CommonResp<T> resp = new CommonResp<>();
        resp.code = CodeEnum.SERVICE_ERROR.getCode();
        resp.message = CodeEnum.SERVICE_ERROR.getMsg();
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> fail(CodeEnum state) {
        CommonResp<T> resp = new CommonResp<>();
        resp.code = state.getCode();
        resp.message = state.getMsg();
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> fail(CodeEnum state, String message) {
        CommonResp<T> resp = new CommonResp<>();
        resp.code = state.getCode();
        resp.message = message;
        return resp;
    }

    /**
     * 创建一个对象，以ok的状态
     *
     * @return 结果信息
     */
    public static <T> CommonResp<T> fail(int state, String message) {
        CommonResp<T> resp = new CommonResp<>();
        resp.code = state;
        resp.message = message;
        return resp;
    }

}
