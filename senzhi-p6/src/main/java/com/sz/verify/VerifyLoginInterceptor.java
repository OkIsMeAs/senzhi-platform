package com.sz.verify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

import com.sz.common.SessionKeys;

/**
 * ★ 验证专用：登录拦截桩（模拟 P1 登录拦截器）。不随模块合并。
 */
public class VerifyLoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser != null) {
            return true;
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
