package com.sz.field.service;

import java.util.List;

import com.sz.common.LoginUser;
import com.sz.field.entity.Project;

/**
 * 调查项目服务：任务表单下拉数据源与项目维护。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public interface ProjectService {

    List<Project> list(LoginUser viewer);

    void save(Project project, LoginUser operator);

    void remove(Long id, LoginUser operator);
}
