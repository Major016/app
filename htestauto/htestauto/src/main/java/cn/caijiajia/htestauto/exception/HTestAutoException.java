package cn.caijiajia.htestauto.exception;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
public class HTestAutoException extends RuntimeException {

    private Integer code;
    private String message;

    public HTestAutoException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public HTestAutoException(String message) {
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
