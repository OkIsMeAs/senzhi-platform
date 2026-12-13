package com.senzhi.module.sys.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PasswordUtil;
import com.senzhi.module.sys.mapper.RoleMapper;
import com.senzhi.module.sys.mapper.UserMapper;
import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.AuthService;

/**
 * 认证服务实现：SHA-256 加盐，登录失败统一提示，注册默认授予 ROLE_USER。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("authService")
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public LoginUser login(String username, String password, String ip) {
        if (isBlank(username) || isBlank(password)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请输入账号与密码");
        }
        SysUser user = userMapper.selectByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(user.getSalt(), password, user.getPassword())) {
            throw new BusinessException(ErrorCode.ACCOUNT_OR_PWD_ERROR, "账号或密码错误");
        }
        if ("DISABLED".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED, "账号已禁用，请联系管理员");
        }
        userMapper.updateLoginInfo(user.getId(), ip);
        return buildLoginUser(user);
    }

    @Override
    public void register(SysUser user, String rawPassword) {
        if (user == null || isBlank(user.getUsername()) || isBlank(user.getUserNo())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "登录名与学号工号必填");
        }
        if (isBlank(rawPassword) || rawPassword.length() < 6) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "密码至少 6 位");
        }
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "登录名已被占用");
        }
        if (userMapper.selectByUserNo(user.getUserNo()) != null) {
            throw new BusinessException(ErrorCode.USER_NO_EXISTS, "学号工号已被占用");
        }
        String salt = PasswordUtil.randomSalt();
        user.setSalt(salt);
        user.setPassword(PasswordUtil.hash(salt, rawPassword));
        if (!isBlank(user.getSecretAnswer())) {
            user.setSecretAnswer(PasswordUtil.hashSecret(user.getSecretAnswer()));
        }
        user.setStatus("ENABLED");
        userMapper.insertUser(user);

        SysRole defaultRole = roleMapper.selectByCode("ROLE_USER");
        if (defaultRole != null) {
            roleMapper.grantRole(user.getId(), defaultRole.getId(), user.getId(), user.getId());
        }
    }

    @Override
    public void resetPassword(String username, String secretAnswer, String newPassword) {
        if (isBlank(newPassword) || newPassword.length() < 6) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "新密码至少 6 位");
        }
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        if (isBlank(user.getSecretAnswer())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该账号未设置密保问题，请联系管理员重置");
        }
        if (!PasswordUtil.matchesSecret(secretAnswer, user.getSecretAnswer())) {
            throw new BusinessException(ErrorCode.SECRET_ANSWER_ERROR, "密保答案不正确");
        }
        String salt = PasswordUtil.randomSalt();
        userMapper.updatePassword(user.getId(), PasswordUtil.hash(salt, newPassword), salt);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (isBlank(newPassword) || newPassword.length() < 6) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "新密码至少 6 位");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        if (!PasswordUtil.matches(user.getSalt(), oldPassword == null ? "" : oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.OLD_PASSWORD_ERROR, "原密码不正确");
        }
        String salt = PasswordUtil.randomSalt();
        userMapper.updatePassword(user.getId(), PasswordUtil.hash(salt, newPassword), salt);
    }

    @Override
    public String secretQuestion(String username) {
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        return user.getSecretQuestion();
    }

    @Override
    public LoginUser refresh(Long userId) {
        if (userId == null) {
            return null;
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null || "DISABLED".equals(user.getStatus())) {
            return null;
        }
        return buildLoginUser(user);
    }

    private LoginUser buildLoginUser(SysUser user) {
        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setOrgId(user.getOrgId());
        List<SysRole> roles = userMapper.selectRolesByUser(user.getId());
        for (SysRole role : roles) {
            loginUser.getRoleCodes().add(role.getRoleCode());
            if (role.getPermCodes() != null && role.getPermCodes().length() > 0) {
                String[] parts = role.getPermCodes().split(",");
                for (int i = 0; i < parts.length; i++) {
                    if (!isBlank(parts[i])) {
                        loginUser.getPermSet().add(parts[i].trim());
                    }
                }
            }
        }
        if (!loginUser.getRoleCodes().isEmpty()) {
            loginUser.setActiveRole(loginUser.getRoleCodes().get(0));
        }
        return loginUser;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
