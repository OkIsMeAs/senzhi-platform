package com.senzhi.common;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.UUID;

import javax.servlet.http.HttpSession;
import org.springframework.web.util.WebUtils;

/**
 * 一次性表单令牌，防重复提交。写操作页面生成，提交时校验。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class TokenUtil {

    private static final int MAX_PENDING_FORMS = 64;

    private TokenUtil() {
    }

    public static String create(HttpSession session) {
        String token = UUID.randomUUID().toString().replace("-", "");
        synchronized (WebUtils.getSessionMutex(session)) {
            FormTokens tokens = pendingTokens(session);
            tokens.add(token);
            if (tokens.size() > MAX_PENDING_FORMS) {
                Iterator<String> earliest = tokens.iterator();
                earliest.next();
                earliest.remove();
            }
            session.setAttribute(SessionKeys.FORM_TOKEN, tokens);
        }
        return token;
    }

    public static void check(HttpSession session, String token) {
        if (session == null || token == null) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "表单已失效或重复提交，请刷新后重试");
        }
        synchronized (WebUtils.getSessionMutex(session)) {
            FormTokens tokens = pendingTokens(session);
            if (!tokens.remove(token)) {
                throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "表单已失效或重复提交，请刷新后重试");
            }
            session.setAttribute(SessionKeys.FORM_TOKEN, tokens);
        }
    }

    private static FormTokens pendingTokens(HttpSession session) {
        Object saved = session.getAttribute(SessionKeys.FORM_TOKEN);
        if (saved instanceof FormTokens) {
            return (FormTokens) saved;
        }
        FormTokens tokens = new FormTokens();
        if (saved instanceof String) {
            tokens.add((String) saved);
        }
        return tokens;
    }

    private static final class FormTokens extends LinkedHashSet<String> {
        private static final long serialVersionUID = 1L;
    }
}
