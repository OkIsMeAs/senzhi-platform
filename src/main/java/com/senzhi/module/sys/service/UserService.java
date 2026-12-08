package com.senzhi.module.sys.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.query.UserQuery;

/**
 * 账号服务。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface UserService {

    PageResult<SysUser> page(UserQuery query);

    SysUser detail(Long id);

    void save(SysUser user, String rawPassword, List<Long> roleIds, Long operatorId);

    void remove(Long id, Long operatorId);

    void batchRemove(List<Long> ids, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);

    List<SysUser> listForExport(UserQuery query);
}
