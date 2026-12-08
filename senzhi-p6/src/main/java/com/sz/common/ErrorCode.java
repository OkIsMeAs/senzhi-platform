package com.sz.common;

/**
 * ★ P1 公共层占位桩：错误码（通用段）。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
 */
public final class ErrorCode {

    private ErrorCode() {
    }

    public static final int PARAM_ERROR = 10001;
    public static final int NOT_LOGIN = 10002;
    public static final int NO_PERMISSION = 10003;
    public static final int NOT_FOUND = 10004;
    public static final int STATUS_NOT_ALLOWED = 10005;
    public static final int REPEAT_SUBMIT = 10006;
    public static final int SYSTEM_ERROR = 10999;
}
