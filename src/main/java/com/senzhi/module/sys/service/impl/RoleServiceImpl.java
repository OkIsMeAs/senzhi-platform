package com.senzhi.module.sys.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.sys.mapper.RoleMapper;
import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.service.RoleService;

/**
 * 角色服务实现：编码唯一，已被使用的角色不可删除，超级管理员角色不可停用。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("roleService")
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public List<SysRole> list(String keyword) {
        return roleMapper.listRole(keyword);
    }

    @Override
    public SysRole detail(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        return role;
    }

    @Override
    public void save(SysRole role, Long operatorId) {
        if (role == null || isBlank(role.getRoleName()) || isBlank(role.getRoleCode())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "角色名称与编码必填");
        }
        if (role.getId() == null) {
            if (roleMapper.selectByCode(role.getRoleCode()) != null) {
                throw new BusinessException(ErrorCode.ROLE_CODE_EXISTS, "角色编码已存在");
            }
            role.setIsSuper(Integer.valueOf(0));
            if (role.getSortNo() == null) {
                role.setSortNo(Integer.valueOf(0));
            }
            if (isBlank(role.getStatus())) {
                role.setStatus("ENABLED");
            }
            role.setCreateBy(operatorId);
            roleMapper.insertRole(role);
            return;
        }
        SysRole existing = roleMapper.selectById(role.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        if (Integer.valueOf(1).equals(existing.getIsSuper()) && "DISABLED".equals(role.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "超级管理员角色不可停用");
        }
        role.setUpdateBy(operatorId);
        roleMapper.updateRole(role);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        SysRole existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        if (Integer.valueOf(1).equals(existing.getIsSuper())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "超级管理员角色不可删除");
        }
        if (roleMapper.countUserByRole(id) > 0) {
            throw new BusinessException(ErrorCode.ROLE_IN_USE, "该角色已分配给账号，不能删除");
        }
        roleMapper.logicDelete(id, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        SysRole existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }
        if (Integer.valueOf(1).equals(existing.getIsSuper()) && "DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "超级管理员角色不可停用");
        }
        roleMapper.updateStatus(id, status, operatorId);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    @Override
    public void batchUpdateStatus(List<Long> ids, String status, Long operatorId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先选择角色");
        }
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        for (int i = 0; i < ids.size(); i++) {
            updateStatus(ids.get(i), status, operatorId);
        }
    }
}
