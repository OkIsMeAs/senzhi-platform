package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：未登录的页面请求跳登录页，AJAX 请求返回 10002。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object loginUser = session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser != null) {
            return true;
        }
        if (isAjax(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.toJson(Result.fail(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录")));
            return false;
        }
        response.sendRedirect(request.getContextPath() + "/sys/auth/login");
        return false;
    }

    private boolean isAjax(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.indexOf("application/json") >= 0;
    }
}
