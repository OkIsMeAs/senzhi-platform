package com.senzhi.module.sys.service;

import java.util.List;

import com.senzhi.module.sys.pojo.SysRole;

/**
 * 角色服务。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface RoleService {

    List<SysRole> list(String keyword);

    SysRole detail(Long id);

    void save(SysRole role, Long operatorId);

    void remove(Long id, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);

    /** 批量启用/停用：逐条复用单条逻辑，内置超管角色不可停用等保护照常生效。 */
    void batchUpdateStatus(List<Long> ids, String status, Long operatorId);
}
