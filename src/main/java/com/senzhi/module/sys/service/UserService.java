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

    /** 批量启用/禁用：逐条复用单条逻辑，最后一个可用超管等保护照常生效。 */
    void batchUpdateStatus(List<Long> ids, String status, Long operatorId);

    List<SysUser> listForExport(UserQuery query);

    /** 本人维护个人资料：只允许改真实姓名、邮箱、手机号，角色与状态不在此处变更。 */
    void updateProfile(Long userId, String realName, String email, String phone);
}
