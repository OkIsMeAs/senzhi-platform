package com.sz.field.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sz.field.entity.Project;

/**
 * 调查项目 Mapper，对应 project 表。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Mapper
public interface ProjectMapper {

    List<Project> listByOrg(@Param("orgId") Long orgId, @Param("isAdmin") boolean isAdmin);

    Project selectById(@Param("id") Long id);

    int insertProject(Project project);

    int updateProject(Project project);

    int deleteById(@Param("id") Long id);
}
