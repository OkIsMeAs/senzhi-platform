package com.senzhi.common;

import java.io.Serializable;

/**
 * 统一响应体：{code, msg, data}。code=0 成功，非 0 见 ErrorCode。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;
    private String msg;
    private T data;

    public Result() {
    }

    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<T>(0, "ok", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<T>(0, "ok", data);
    }

    public static <T> Result<T> ok(String msg, T data) {
        return new Result<T>(0, msg, data);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<T>(code, msg, null);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
