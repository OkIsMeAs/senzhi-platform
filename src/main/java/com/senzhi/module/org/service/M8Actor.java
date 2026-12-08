package com.senzhi.module.org.service;

import javax.servlet.http.HttpSession;
import com.senzhi.common.LoginUser;
import com.senzhi.common.SessionKeys;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;

/**
 * org / geo 模块，从 M1 会话读取的操作身份。
 * @author M8
 * @since 2026-12-08
 */
public final class M8Actor {
    private final Long userId;
    private final String role;

    private M8Actor(Long userId, String role) {
        this.userId = userId;
        this.role = role;
    }

    /**
     * 从统一登录会话取得操作人和当前执行身份。
     * @param session 当前请求的会话
     * @return 已登录的操作身份
     * @throws BusinessException 业务条件校验失败
     */
    public static M8Actor from(HttpSession session) {
        Object user = session.getAttribute(SessionKeys.LOGIN_USER);
        if (!(user instanceof LoginUser) || ((LoginUser) user).getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        Object role = session.getAttribute(SessionKeys.LOGIN_ACTIVE_ROLE);
        return new M8Actor(((LoginUser) user).getId(), role instanceof String ? (String) role : "");
    }

    /** @return 当前账号主键 */
    public Long getUserId() {
        return userId;
    }

    /** @return 当前身份是否具有全域权限 */
    public boolean isGlobal() {
        return "ROLE_SUPER_ADMIN".equals(role);
    }

    /** @return 当前身份是否为系统管理者 */
    public boolean isSystemManager() {
        return isGlobal() || "ROLE_ADMIN".equals(role);
    }

    /** @return 当前身份是否有单位管理功能权限 */
    public boolean canWrite() {
        return isSystemManager() || "ROLE_ORG_MANAGER".equals(role);
    }
}
