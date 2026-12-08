package com.senzhi.module.sys.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.sys.mapper.RoleMapper;
import com.senzhi.module.sys.mapper.UserMapper;
import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.service.UserRoleService;

/**
 * 用户角色授权实现，唯一写 sys_user_role 的入口。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("userRoleService")
public class UserRoleServiceImpl implements UserRoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public void grantRole(Long userId, String roleCode, Long operatorId) {
        if (userId == null || roleCode == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "账号与角色编码必填");
        }
        SysRole role = roleMapper.selectByCode(roleCode);
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在：" + roleCode);
        }
        if (roleMapper.countUserRole(userId, role.getId()) == 0) {
            roleMapper.grantRole(userId, role.getId(), operatorId, operatorId);
        }
    }

    @Override
    public void revokeRole(Long userId, String roleCode, Long operatorId) {
        SysRole role = roleMapper.selectByCode(roleCode);
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在：" + roleCode);
        }
        roleMapper.deleteUserRoleOne(userId, role.getId());
    }

    @Override
    public void resetRoles(Long userId, List<Long> roleIds, Long operatorId) {
        roleMapper.deleteUserRole(userId);
        if (roleIds == null) {
            return;
        }
        for (Long roleId : roleIds) {
            if (roleId != null) {
                roleMapper.grantRole(userId, roleId, operatorId, operatorId);
            }
        }
    }

    @Override
    public List<String> listRoleCodes(Long userId) {
        return userMapper.selectRoleCodes(userId);
    }
}
