package com.senzhi.module.org.service;

import java.util.Collections;
import java.util.List;
import javax.servlet.http.HttpSession;
import com.senzhi.common.LoginUser;
import com.senzhi.common.SessionKeys;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;

/**
 * org / geo 模块，从 M1 会话读取的操作身份。
 * 权限按登录账号的角色集合判定，避免兼任账号因当前展示身份而失去管理权限。
 * @author M8
 * @since 2026-12-08
 */
public final class M8Actor {
    private final Long userId;
    private final List<String> roles;

    private M8Actor(Long userId, List<String> roles) {
        this.userId = userId;
        this.roles = roles == null ? Collections.<String>emptyList() : roles;
    }

    /**
     * 从统一登录会话取得操作人和角色集合。
     * @param session 当前请求的会话
     * @return 已登录的操作身份
     * @throws BusinessException 业务条件校验失败
     */
    public static M8Actor from(HttpSession session) {
        Object user = session.getAttribute(SessionKeys.LOGIN_USER);
        if (!(user instanceof LoginUser) || ((LoginUser) user).getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return new M8Actor(((LoginUser) user).getId(), ((LoginUser) user).getRoleCodes());
    }

    /** 跨模块调用按登录会话当前选中的角色校验数据范围。 */
    public static M8Actor fromActiveRole(LoginUser user) {
        return new M8Actor(user.getId(), Collections.singletonList(user.getActiveRole()));
    }

    /** @return 当前账号主键 */
    public Long getUserId() {
        return userId;
    }

    /** @return 当前账号是否拥有指定角色 */
    public boolean hasRole(String roleCode) {
        return roles.contains(roleCode);
    }

    /** @return 当前身份是否具有全域权限 */
    public boolean isGlobal() {
        return hasRole("ROLE_SUPER_ADMIN") || hasRole("ROLE_ADMIN");
    }

    /** @return 当前身份是否为系统管理者 */
    public boolean isSystemManager() {
        return isGlobal();
    }

    /** @return 当前身份是否有单位管理功能权限 */
    public boolean canWrite() {
        return isSystemManager() || hasRole("ROLE_ORG_MANAGER");
    }
}
