package cn.caijiajia.htestengine.exception;

/**
 * @author chenxiao
 * @date 2024/3/12
 */
public class HTestEngineException extends RuntimeException {
    private Integer code;
    private String message;

    public HTestEngineException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public HTestEngineException(String message) {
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
