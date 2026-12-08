package com.senzhi.common;

import java.util.UUID;

import javax.servlet.http.HttpSession;

/**
 * 一次性表单令牌，防重复提交。写操作页面生成，提交时校验。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class TokenUtil {

    private TokenUtil() {
    }

    public static String create(HttpSession session) {
        String token = UUID.randomUUID().toString().replace("-", "");
        session.setAttribute(SessionKeys.FORM_TOKEN, token);
        return token;
    }

    public static void check(HttpSession session, String token) {
        Object expect = session == null ? null : session.getAttribute(SessionKeys.FORM_TOKEN);
        if (expect == null || token == null || !expect.toString().equals(token)) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "表单已失效或重复提交，请刷新后重试");
        }
        session.removeAttribute(SessionKeys.FORM_TOKEN);
    }
}
