package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.SysRole;

/**
 * 角色与用户角色关系 Mapper，对应 sys_role、sys_user_role。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface RoleMapper {

    List<SysRole> listRole(@Param("keyword") String keyword);

    SysRole selectById(@Param("id") Long id);

    SysRole selectByCode(@Param("roleCode") String roleCode);

    int insertRole(SysRole role);

    int updateRole(SysRole role);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int countUserByRole(@Param("roleId") Long roleId);

    int grantRole(@Param("userId") Long userId, @Param("roleId") Long roleId,
                  @Param("grantBy") Long grantBy, @Param("createBy") Long createBy);

    int deleteUserRole(@Param("userId") Long userId);

    int deleteUserRoleOne(@Param("userId") Long userId, @Param("roleId") Long roleId);

    int countUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
