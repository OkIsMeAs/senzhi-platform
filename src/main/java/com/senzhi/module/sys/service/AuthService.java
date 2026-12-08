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
}
