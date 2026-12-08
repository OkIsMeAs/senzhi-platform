package com.sz.field.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.field.entity.Project;
import com.sz.field.mapper.FieldTaskMapper;
import com.sz.field.mapper.ProjectMapper;
import com.sz.field.service.ProjectService;

/**
 * 调查项目服务实现：有任务历史的项目限制删除。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Service("fieldProjectService")
public class ProjectServiceImpl extends FieldServiceSupport implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private FieldTaskMapper taskMapper;

    @Override
    public List<Project> list(LoginUser viewer) {
        List<Project> list = projectMapper.listByOrg(viewer == null ? null : viewer.getOrgId(), isAdmin(viewer));
        for (Project project : list) {
            project.setLeaderName(userService.displayName(project.getLeaderId()));
        }
        return list;
    }

    @Override
    public void save(Project project, LoginUser operator) {
        if (project == null || isBlank(project.getName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "项目名称必填");
        }
        Long orgId = orgIdOf(operator, project.getOrgId());
        if (orgId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "所属单位缺失");
        }
        project.setOrgId(orgId);
        if (project.getId() == null) {
            projectMapper.insertProject(project);
            return;
        }
        Project existing = projectMapper.selectById(project.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "项目不存在");
        }
        if (!isAdmin(operator) && operator.getOrgId() != null
                && !operator.getOrgId().equals(existing.getOrgId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能操作本单位项目");
        }
        projectMapper.updateProject(project);
    }

    @Override
    public void remove(Long id, LoginUser operator) {
        Project existing = projectMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "项目不存在");
        }
        if (!isAdmin(operator) && operator.getOrgId() != null
                && !operator.getOrgId().equals(existing.getOrgId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能操作本单位项目");
        }
        if (taskMapper.countByProject(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "项目下存在任务，不可删除");
        }
        projectMapper.deleteById(id);
    }
}
