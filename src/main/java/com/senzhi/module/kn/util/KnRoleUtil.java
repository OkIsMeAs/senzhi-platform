package com.senzhi.module.kn.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.senzhi.common.LoginUser;
import com.senzhi.module.kn.constant.KnConstants;

/**
 * kn 模块角色判断：区分“后台维护”与“前台浏览”，供控制器选择数据权限。
 * 模块：kn（M2）　日期：2026-12-09
 */
public final class KnRoleUtil {

    /** 具备物种与分类维护权限的角色 */
    private static final List<String> MANAGE_ROLES = Collections.unmodifiableList(Arrays.asList(
            KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT));

    private KnRoleUtil() {
    }

    /** 建议审核权限：仅管理员与超级管理员可审核，专家只负责档案维护。 */
    public static boolean canReviewSuggestions(LoginUser user) {
        if (user == null || user.getRoleCodes() == null) {
            return false;
        }
        return user.getRoleCodes().contains(KnConstants.ROLE_ADMIN)
                || user.getRoleCodes().contains(KnConstants.ROLE_SUPER_ADMIN);
    }

    /**
     * 判断当前登录人是否具备后台维护权限。
     *
     * @param loginUser 登录态对象，可为空
     * @return true 表示可查看全部状态并执行写操作
     */
    public static boolean canManage(LoginUser loginUser) {
        if (loginUser == null || loginUser.getRoleCodes() == null) {
            return false;
        }
        for (String roleCode : loginUser.getRoleCodes()) {
            if (MANAGE_ROLES.contains(roleCode)) {
                return true;
            }
        }
        return false;
    }
}
