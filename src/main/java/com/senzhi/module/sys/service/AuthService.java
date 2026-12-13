package com.senzhi.module.sys.service;

import com.senzhi.common.LoginUser;
import com.senzhi.module.sys.pojo.SysUser;

/**
 * 认证服务：登录、注册、找回与修改口令。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface AuthService {

    LoginUser login(String username, String password, String ip);

    void register(SysUser user, String rawPassword);

    void resetPassword(String username, String secretAnswer, String newPassword);

    void changePassword(Long userId, String oldPassword, String newPassword);

    /** 取密保问题，账号不存在时抛业务异常。 */
    String secretQuestion(String username);

    /**
     * 复核会话：账号被删除或禁用返回 null，否则返回按当前库内角色/权限重建的登录视图。
     * 由 SessionGuardInterceptor 在每个请求上调用，保证禁用与改角色即时生效。
     */
    LoginUser refresh(Long userId);
}
