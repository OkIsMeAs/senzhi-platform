package com.senzhi.module.ex.support;

import java.util.List;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.module.ex.ExErrorCode;
import com.senzhi.module.ex.pojo.ExQuestion;

/** M7 的数据权限判定（白名单式）。 模块：ex　作者：M7　日期：2026-12-08 */
public final class ExPermission {

    /** 管理员角色编码。 */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    /** 超级管理员角色编码。 */
    public static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    /** 专家角色编码。 */
    public static final String ROLE_EXPERT = "ROLE_EXPERT";

    private ExPermission() {
    }

    /** 是否管理员（含超管）。 */
    public static boolean isAdmin(LoginUser user) {
        return hasRole(user, ROLE_ADMIN) || hasRole(user, ROLE_SUPER_ADMIN);
    }

    /** 是否专家。注意：这里只看角色，不看 ex_profile 状态，启用与否由认证流程保证。 */
    public static boolean isExpert(LoginUser user) {
        return hasRole(user, ROLE_EXPERT);
    }

    public static boolean hasRole(LoginUser user, String roleCode) {
        if (user == null || user.getRoleCodes() == null) {
            return false;
        }
        List<String> roles = user.getRoleCodes();
        return roles.contains(roleCode);
    }

    /** 登录校验：会话里没有用户直接抛 10002。 */
    public static LoginUser requireLogin(LoginUser user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return user;
    }

    /** 管理员校验。 */
    public static void requireAdmin(LoginUser user) {
        requireLogin(user);
        if (!isAdmin(user)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只有管理员可以执行该操作");
        }
    }

    /** 专家校验。 */
    public static void requireExpert(LoginUser user) {
        requireLogin(user);
        if (!isExpert(user)) {
            throw new BusinessException(ExErrorCode.NOT_EXPERT, "只有认证专家可以执行该操作");
        }
    }

    /** 问题可见性：提问人、受理专家、管理员、或已公开，四者满足其一。 */
    public static void requireVisible(ExQuestion question, LoginUser user) {
        requireLogin(user);
        if (isAdmin(user)) {
            return;
        }
        boolean isAsker = question.getAskerId() != null && question.getAskerId().equals(user.getId());
        boolean isExpert = question.getExpertId() != null && question.getExpertId().equals(user.getId());
        boolean isPublic = question.getIsPublic() != null && question.getIsPublic().intValue() == 1;
        if (!isAsker && !isExpert && !isPublic) {
            throw new BusinessException(ExErrorCode.QUESTION_NOT_VISIBLE, "该问题未公开，无权查看");
        }
    }

    /** 必须是该问题的受理专家本人（管理员不代答，避免「谁答的」记录失真）。 */
    public static void requireAssignedExpert(ExQuestion question, LoginUser user) {
        requireExpert(user);
        if (question.getExpertId() == null || !question.getExpertId().equals(user.getId())) {
            throw new BusinessException(ExErrorCode.NOT_ASSIGNED_EXPERT, "该问题未分派给你，不能处理");
        }
    }

    /** 必须是提问人本人（管理员可代为关闭）。 */
    public static void requireAsker(ExQuestion question, LoginUser user) {
        requireLogin(user);
        if (isAdmin(user)) {
            return;
        }
        if (question.getAskerId() == null || !question.getAskerId().equals(user.getId())) {
            throw new BusinessException(ExErrorCode.NOT_ASKER, "只有提问人可以执行该操作");
        }
    }
}
