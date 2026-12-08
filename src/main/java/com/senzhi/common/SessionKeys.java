package com.senzhi.common;

/**
 * 会话属性名，全组固定五个，不得自造。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class SessionKeys {

    private SessionKeys() {
    }

    public static final String LOGIN_USER = "LOGIN_USER";
    public static final String LOGIN_ROLE_LIST = "LOGIN_ROLE_LIST";
    public static final String LOGIN_ACTIVE_ROLE = "LOGIN_ACTIVE_ROLE";
    public static final String LOGIN_PERM_SET = "LOGIN_PERM_SET";
    public static final String FORM_TOKEN = "FORM_TOKEN";
}
