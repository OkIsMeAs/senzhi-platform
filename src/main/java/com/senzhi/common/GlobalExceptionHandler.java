package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;

import org.apache.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * 全局异常处理：AJAX 返回统一 Result，页面请求跳错误页。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Object handleBusiness(BusinessException e, HttpServletRequest request) {
        LOG.warn("业务异常: " + e.getMessage());
        return build(e.getCode(), e.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public Object handleOther(Exception e, HttpServletRequest request) {
        LOG.error("系统异常", e);
        return build(ErrorCode.SYSTEM_ERROR, "系统繁忙，请稍后重试", request);
    }

    private Object build(int code, String message, HttpServletRequest request) {
        if (isAjax(request)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.valueOf("application/json;charset=UTF-8"))
                    .body(Result.fail(code, message));
        }
        ModelAndView view = new ModelAndView("common/error");
        view.addObject("message", message);
        return view;
    }

    private boolean isAjax(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.indexOf("application/json") >= 0;
    }
}
