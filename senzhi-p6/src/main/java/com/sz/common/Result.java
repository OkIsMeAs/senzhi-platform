package com.sz.common;

import java.io.Serializable;

/**
 * ★ P1 公共层占位桩：统一响应体 {code, msg, data}。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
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
