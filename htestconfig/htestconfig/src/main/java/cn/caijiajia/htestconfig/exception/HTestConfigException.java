package cn.caijiajia.htestconfig.exception;

/**
 * @Author chenjincheng
 * @Description
 * @Date 2025/08/26
 **/
public class HTestConfigException extends RuntimeException {

    private Integer code;
    private String message;

    public HTestConfigException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public HTestConfigException(String message) {
        this.code = 500;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
