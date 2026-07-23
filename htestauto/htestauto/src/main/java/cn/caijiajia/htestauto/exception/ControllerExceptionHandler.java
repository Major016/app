package cn.caijiajia.htestauto.exception;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.SQLException;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@RestControllerAdvice
public class ControllerExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ControllerExceptionHandler.class);

    @ExceptionHandler(SQLException.class)
    public CommonResp<String> sqlExceptionHandler(HttpServletRequest request, HttpServletResponse response, SQLException e) {
        log.error("errorInfo: ", e);
        return CommonRespUtils.error(e.getMessage());
    }

    @ExceptionHandler(HTestAutoException.class)
    public CommonResp<String> appExceptionHandler(HttpServletRequest request, HttpServletResponse response, HTestAutoException e) {
        log.warn("warnInfo: ", e);
        return CommonRespUtils.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public CommonResp<String> exceptionHandler(HttpServletResponse response, Exception e) {
        log.error("errorInfo: ", e);
        return CommonRespUtils.error(e.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    public CommonResp<String> nullPointerExceptionHandler(HttpServletResponse response, NullPointerException e) {
        log.error("空指针: ", e);
        return CommonRespUtils.error("系统繁忙，请稍后再试");
    }
}
