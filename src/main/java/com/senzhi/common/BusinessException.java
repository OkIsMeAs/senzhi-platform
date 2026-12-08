package com.senzhi.common;

/**
 * 业务异常：携带错误码，由全局异常处理器统一转换为 Result。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        this(ErrorCode.SYSTEM_ERROR, message);
    }

    public int getCode() {
        return code;
    }
}
