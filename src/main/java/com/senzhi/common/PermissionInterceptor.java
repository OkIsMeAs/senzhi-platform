package com.senzhi.common;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 权限拦截器：读取 @RequireRole，会话角色满足其一即放行，超级管理员直通。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod method = (HandlerMethod) handler;
        RequireRole requireRole = method.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }
        HttpSession session = request.getSession(false);
        LoginUser loginUser = session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        List<String> roles = loginUser.getRoleCodes();
        if (roles != null && roles.contains("ROLE_SUPER_ADMIN")) {
            return true;
        }
        String[] allow = requireRole.value();
        for (int i = 0; i < allow.length; i++) {
            if (roles != null && roles.contains(allow[i])) {
                return true;
            }
        }
        throw new BusinessException(ErrorCode.NO_PERMISSION, "当前身份无权访问该功能");
    }
}
