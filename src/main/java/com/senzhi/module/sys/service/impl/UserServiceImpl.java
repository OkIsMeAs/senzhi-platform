package com.senzhi.module.sys.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.common.PasswordUtil;
import com.senzhi.module.sys.mapper.UserMapper;
import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.query.UserQuery;
import com.senzhi.module.sys.service.UserRoleService;
import com.senzhi.module.sys.service.UserService;

/**
 * 账号服务实现：逻辑删除、口令加盐、最后一个超级管理员保护。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("userService")
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleService userRoleService;

    @Override
    public PageResult<SysUser> page(UserQuery query) {
        int total = userMapper.countUser(query);
        List<SysUser> list;
        if (total == 0) {
            list = new ArrayList<SysUser>();
        } else {
            list = userMapper.pageUser(query, query.getOffset(), query.getPageSize());
            for (SysUser user : list) {
                mask(user);
                fillRoles(user);
            }
        }
        return PageResult.of(query, total, list);
    }

    @Override
    public SysUser detail(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        mask(user);
        fillRoles(user);
        return user;
    }

    @Override
    public void save(SysUser user, String rawPassword, List<Long> roleIds, Long operatorId) {
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "参数不能为空");
        }
        if (user.getId() == null) {
            if (isBlank(user.getUsername()) || isBlank(user.getUserNo())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "登录名与学号工号必填");
            }
            if (userMapper.selectByUsername(user.getUsername()) != null) {
                throw new BusinessException(ErrorCode.USERNAME_EXISTS, "登录名已被占用");
            }
            if (userMapper.selectByUserNo(user.getUserNo()) != null) {
                throw new BusinessException(ErrorCode.USER_NO_EXISTS, "学号工号已被占用");
            }
            String salt = PasswordUtil.randomSalt();
            String plain = isBlank(rawPassword) ? "123456" : rawPassword;
            user.setSalt(salt);
            user.setPassword(PasswordUtil.hash(salt, plain));
            if (isBlank(user.getStatus())) {
                user.setStatus("ENABLED");
            }
            user.setCreateBy(operatorId);
            userMapper.insertUser(user);
            userRoleService.resetRoles(user.getId(), roleIds, operatorId);
            return;
        }

        SysUser existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        if (!isBlank(user.getUsername())) {
            SysUser sameName = userMapper.selectByUsername(user.getUsername());
            if (sameName != null && !sameName.getId().equals(user.getId())) {
                throw new BusinessException(ErrorCode.USERNAME_EXISTS, "登录名已被占用");
            }
        }
        if ("DISABLED".equals(user.getStatus())) {
            checkLastSuperAdmin(user.getId());
        }
        user.setUpdateBy(operatorId);
        userMapper.updateUser(user);
        if (!isBlank(rawPassword)) {
            if (rawPassword.length() < 6) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "密码至少 6 位");
            }
            String salt = PasswordUtil.randomSalt();
            userMapper.updatePassword(user.getId(), PasswordUtil.hash(salt, rawPassword), salt);
        }
        if (roleIds != null) {
            userRoleService.resetRoles(user.getId(), roleIds, operatorId);
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        SysUser existing = userMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "账号不存在");
        }
        checkLastSuperAdmin(id);
        userMapper.logicDelete(id, operatorId);
    }

    @Override
    public void batchRemove(List<Long> ids, Long operatorId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择要删除的账号");
        }
        for (Long id : ids) {
            checkLastSuperAdmin(id);
        }
        userMapper.batchLogicDelete(ids, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        if ("DISABLED".equals(status)) {
            checkLastSuperAdmin(id);
        }
        userMapper.updateStatus(id, status, operatorId);
    }

    @Override
    public List<SysUser> listForExport(UserQuery query) {
        List<SysUser> list = userMapper.listForExport(query);
        for (SysUser user : list) {
            mask(user);
        }
        return list;
    }

    private void checkLastSuperAdmin(Long userId) {
        if (userId == null) {
            return;
        }
        int isSuper = userMapper.countSuperAdminOfUser(userId);
        if (isSuper > 0 && userMapper.countEnabledSuperAdmin() <= 1) {
            throw new BusinessException(ErrorCode.LAST_SUPER_ADMIN, "系统必须保留至少一个可用的超级管理员");
        }
    }

    @Override
    public void updateProfile(Long userId, String realName, String email, String phone) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        if (isBlank(realName)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "真实姓名不能为空");
        }
        if (!isBlank(email) && !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱格式不正确");
        }
        if (!isBlank(phone) && !phone.trim().matches("^1\\d{10}$")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "手机号格式不正确");
        }
        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setRealName(realName.trim());
        patch.setEmail(isBlank(email) ? "" : email.trim());
        patch.setPhone(isBlank(phone) ? "" : phone.trim());
        patch.setUpdateBy(userId);
        userMapper.updateUser(patch);
    }

    @Override
    public void batchUpdateStatus(List<Long> ids, String status, Long operatorId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先选择账号");
        }
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        for (int i = 0; i < ids.size(); i++) {
            updateStatus(ids.get(i), status, operatorId);
        }
    }

    private void fillRoles(SysUser user) {
        List<SysRole> roles = userMapper.selectRolesByUser(user.getId());
        List<Long> roleIds = new ArrayList<Long>();
        StringBuilder names = new StringBuilder();
        for (SysRole role : roles) {
            roleIds.add(role.getId());
            if (names.length() > 0) {
                names.append("、");
            }
            names.append(role.getRoleName());
        }
        user.setRoleIds(roleIds);
        user.setRoleNames(names.toString());
    }

    private void mask(SysUser user) {
        user.setPassword(null);
        user.setSalt(null);
        user.setSecretAnswer(null);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
