package com.senzhi.module.wk.port;

import java.util.List;

/**
 * 只读权限端口：复用 M1 已交付的 UserRoleService.listRoleCodes，供 M9 在 Service 层做数据归属校验。
 * 本端口只是对现有公共服务的只读适配，不新增跨模块契约、不直连他人表。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface PermissionPort {

    /**
     * 用户角色编码集合。
     *
     * @param userId 用户主键
     * @return 角色编码，服务不可用时返回 null
     */
    List<String> roleCodes(Long userId);
}
