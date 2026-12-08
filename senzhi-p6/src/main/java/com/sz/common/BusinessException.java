package com.sz.common;

/**
 * ★ P1 公共层占位桩：业务异常，由全局异常处理器统一转 Result。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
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
