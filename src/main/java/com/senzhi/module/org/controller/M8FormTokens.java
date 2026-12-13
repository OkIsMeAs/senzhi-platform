package com.senzhi.module.org.controller;

import java.net.URI;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.log4j.Logger;
import org.springframework.web.util.WebUtils;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.TokenUtil;

/**
 * org / geo 模块，复用 M1 表单令牌及请求来源校验。
 * @author M8
 * @since 2026-12-08
 */
public final class M8FormTokens {
    private static final Logger LOG = Logger.getLogger(M8FormTokens.class);

    private M8FormTokens() {
    }

    /**
     * 生成一次性表单令牌。
     * @param session 当前登录会话
     * @return 表单令牌
     */
    public static String issue(HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            return TokenUtil.create(session);
        }
    }

    /**
     * 校验同源请求并以原子操作消耗令牌。
     * @param request 写请求
     * @param session 当前登录会话
     * @param token 线上表单令牌
     * @throws BusinessException 来源不符或令牌失效
     */
    public static void consume(HttpServletRequest request, HttpSession session, String token) {
        checkOrigin(request, request.getHeader("Origin"));
        checkOrigin(request, request.getHeader("Referer"));
        synchronized (WebUtils.getSessionMutex(session)) {
            TokenUtil.check(session, token);
        }
    }

    private static void checkOrigin(HttpServletRequest request, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException exception) {
            LOG.debug("M8 写请求来源头格式无效");
            throw new BusinessException(ErrorCode.NO_PERMISSION, "请求来源无效");
        }
        int port = uri.getPort() >= 0 ? uri.getPort() : ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80);
        if (!request.getScheme().equalsIgnoreCase(uri.getScheme())
                || !request.getServerName().equalsIgnoreCase(uri.getHost()) || request.getServerPort() != port) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "请在森知平台页面发起操作");
        }
    }
}
