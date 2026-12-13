package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

import com.senzhi.module.mobile.support.MobileTokenStore;

/**
 * 移动端令牌拦截器：校验 X-Token（或 token 参数），通过后把登录态放进 request。
 * 只挂在 /api/** 上，PC 端的 Session 登录链路完全不受影响。
 * 模块：公共层　作者：M1　日期：2026-12-13
 */
public class MobileAuthInterceptor implements HandlerInterceptor {

    /** request 属性名，控制器用 @RequestAttribute 或 request.getAttribute 取。 */
    public static final String LOGIN_USER_ATTR = "MOBILE_LOGIN_USER";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String token = request.getHeader("X-Token");
        if (token == null || token.trim().length() == 0) {
            token = request.getParameter("token");
        }
        LoginUser loginUser = MobileTokenStore.get(token);
        if (loginUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.toJson(Result.fail(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录")));
            return false;
        }
        request.setAttribute(LOGIN_USER_ATTR, loginUser);
        return true;
    }
}