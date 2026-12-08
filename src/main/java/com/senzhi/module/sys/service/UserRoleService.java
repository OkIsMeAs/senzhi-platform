package com.senzhi.module.sys.service;

import java.util.List;

/**
 * 用户角色授权服务。M7 专家审核通过后的角色授予只走本接口，不直接写 sys_user_role。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface UserRoleService {

    void grantRole(Long userId, String roleCode, Long operatorId);

    void revokeRole(Long userId, String roleCode, Long operatorId);

    void resetRoles(Long userId, List<Long> roleIds, Long operatorId);

    List<String> listRoleCodes(Long userId);
}
