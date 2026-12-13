package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

import com.senzhi.module.sys.service.AuthService;

/**
 * 会话守卫：每个已登录请求复核账号状态与角色权限。
 * 账号被禁用或删除 → 立即销毁会话并按未登录响应；角色、权限、姓名变更 → 就地刷新会话，无需重新登录。
 * 只读复核，不改变任何业务数据。
 * 模块：公共层　作者：M1　日期：2026-12-13
 */
public class SessionGuardInterceptor implements HandlerInterceptor {

    private AuthService authService;

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return true;
        }
        Object cached = session.getAttribute(SessionKeys.LOGIN_USER);
        if (!(cached instanceof LoginUser)) {
            return true;
        }
        LoginUser old = (LoginUser) cached;
        LoginUser fresh = authService.refresh(old.getId());
        if (fresh == null) {
            session.invalidate();
            writeNotLogin(request, response);
            return false;
        }
        if (changed(old, fresh)) {
            session.setAttribute(SessionKeys.LOGIN_USER, fresh);
            session.setAttribute(SessionKeys.LOGIN_ROLE_LIST, fresh.getRoleCodes());
            session.setAttribute(SessionKeys.LOGIN_ACTIVE_ROLE, fresh.getActiveRole());
            session.setAttribute(SessionKeys.LOGIN_PERM_SET, fresh.getPermSet());
        }
        return true;
    }

    /** 角色、权限、姓名、单位任一变化都需要刷新会话，否则菜单与鉴权会出现旧值。 */
    private boolean changed(LoginUser old, LoginUser fresh) {
        if (old.getRoleCodes() == null || !old.getRoleCodes().equals(fresh.getRoleCodes())) {
            return true;
        }
        if (old.getPermSet() == null || !old.getPermSet().equals(fresh.getPermSet())) {
            return true;
        }
        if (!sameText(old.getRealName(), fresh.getRealName())) {
            return true;
        }
        return !(old.getOrgId() == null ? fresh.getOrgId() == null : old.getOrgId().equals(fresh.getOrgId()));
    }

    private boolean sameText(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private void writeNotLogin(HttpServletRequest request, HttpServletResponse response) throws Exception {
        if (isAjax(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.toJson(
                    Result.fail(ErrorCode.NOT_LOGIN, "账号状态已变更，请重新登录")));
            return;
        }
        response.sendRedirect(request.getContextPath() + "/sys/auth/login");
    }

    private boolean isAjax(HttpServletRequest request) {
        if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.indexOf("application/json") >= 0;
    }
}