package com.sz.field.service.impl;

import org.springframework.beans.factory.annotation.Autowired;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.field.mapper.WorkAreaMapper;
import com.sz.field.entity.WorkArea;
import com.sz.system.service.UserService;

/**
 * field 模块 Service 公共支撑：管理员判定、作业区可见性校验、显示名查询（经 P2 服务）。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public abstract class FieldServiceSupport {

    @Autowired
    protected WorkAreaMapper workAreaMapper;

    @Autowired
    protected UserService userService;

    protected boolean isAdmin(LoginUser user) {
        return user != null && user.getRoleCodes() != null
                && (user.getRoleCodes().contains("ROLE_ADMIN")
                    || user.getRoleCodes().contains("ROLE_SUPER_ADMIN"));
    }

    /** 作业区可见性：管理员全域，其余仅本单位 */
    protected WorkArea requireAreaVisible(Long areaId, LoginUser viewer) {
        WorkArea area = workAreaMapper.selectById(areaId);
        if (area == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "作业区不存在或已删除");
        }
        if (!isAdmin(viewer) && viewer.getOrgId() != null
                && !viewer.getOrgId().equals(area.getOrgId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "作业区不存在或不可见");
        }
        return area;
    }

    protected boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    protected Long orgIdOf(LoginUser user, Long formOrgId) {
        if (isAdmin(user)) {
            return formOrgId == null ? user.getOrgId() : formOrgId;
        }
        return user.getOrgId();
    }
}
