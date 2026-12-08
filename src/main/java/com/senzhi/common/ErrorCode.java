package com.senzhi.common;

/**
 * 错误码。0 成功；10001-10999 全体通用；20001-20999 M1；92001-92999 M1 统计导出。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class ErrorCode {

    private ErrorCode() {
    }

    /** 参数校验失败 */
    public static final int PARAM_ERROR = 10001;
    /** 未登录或会话失效 */
    public static final int NOT_LOGIN = 10002;
    /** 无权限 */
    public static final int NO_PERMISSION = 10003;
    /** 数据不存在 */
    public static final int NOT_FOUND = 10004;
    /** 当前状态不允许该操作 */
    public static final int STATUS_NOT_ALLOWED = 10005;
    /** 重复提交 */
    public static final int REPEAT_SUBMIT = 10006;
    /** 上传校验失败 */
    public static final int UPLOAD_INVALID = 10007;
    /** 系统异常 */
    public static final int SYSTEM_ERROR = 10999;

    /** 账号或密码错误 */
    public static final int ACCOUNT_OR_PWD_ERROR = 20001;
    /** 账号已禁用 */
    public static final int ACCOUNT_DISABLED = 20002;
    /** 登录名已存在 */
    public static final int USERNAME_EXISTS = 20003;
    /** 学号工号已存在 */
    public static final int USER_NO_EXISTS = 20004;
    /** 角色编码已存在 */
    public static final int ROLE_CODE_EXISTS = 20005;
    /** 最后一个超级管理员不可停用或删除 */
    public static final int LAST_SUPER_ADMIN = 20006;
    /** 文件不存在 */
    public static final int FILE_NOT_FOUND = 20007;
    /** 文件类型或大小不合法 */
    public static final int FILE_TYPE_NOT_ALLOWED = 20008;
    /** 密保答案错误 */
    public static final int SECRET_ANSWER_ERROR = 20009;
    /** 原密码错误 */
    public static final int OLD_PASSWORD_ERROR = 20010;
    /** 角色已被使用，不能删除 */
    public static final int ROLE_IN_USE = 20011;
    /** 统计与导出 */
    public static final int STAT_ERROR = 92001;
}
