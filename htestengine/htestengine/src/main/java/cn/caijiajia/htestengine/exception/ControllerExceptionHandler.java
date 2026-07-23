package cn.caijiajia.htestengine.exception;

import cn.caijiajia.htestengine.common.resp.CommonResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.SQLException;

/**
 * @author chenxiao
 * @date 2024/3/12
 */
@RestControllerAdvice
public class ControllerExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ControllerExceptionHandler.class);

    @ExceptionHandler(SQLException.class)
    public CommonResp sqlExceptionHandler(HttpServletRequest request, HttpServletResponse response, SQLException e) {
        log.error("errorInfo: ", e);
        return CommonResp.builder().code(10001).message(e.getMessage()).build();
    }

    @ExceptionHandler(HTestEngineException.class)
    public CommonResp appExceptionHandler(HttpServletRequest request, HttpServletResponse response, HTestEngineException e) {
        log.warn("warnInfo: ", e);
        return CommonResp.builder().code(10001).message(e.getMessage()).build();
    }

    @ExceptionHandler(Exception.class)
    public CommonResp exceptionHandler(HttpServletResponse response, Exception e) {
        log.error("errorInfo: ", e);
        return CommonResp.builder().code(10001).message(e.getMessage()).build();
    }

    @ExceptionHandler(NullPointerException.class)
    public CommonResp nullPointerExceptionHandler(HttpServletResponse response, NullPointerException e) {
        log.error("空指针: ", e);
        return CommonResp.builder().code(10001).message(e.getMessage()).build();
    }
}
