package com.sz.verify;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.Result;

/**
 * ★ 验证专用：全局异常处理桩（模拟 P1 的 @ControllerAdvice，业务异常统一转 Result JSON）。
 * 不随模块合并。
 */
@ControllerAdvice
public class VerifyExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public Result<Void> handleBusiness(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Void> handleOther(Exception e) {
        return Result.fail(ErrorCode.SYSTEM_ERROR, "系统繁忙，请稍后重试");
    }
}
