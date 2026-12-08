package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.query.UserQuery;

/**
 * 用户与用户角色 Mapper，对应 sys_user、sys_user_role、sys_role 只读关联。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface UserMapper {

    SysUser selectById(@Param("id") Long id);

    SysUser selectByUsername(@Param("username") String username);

    SysUser selectByUserNo(@Param("userNo") String userNo);

    List<SysUser> pageUser(@Param("q") UserQuery query, @Param("offset") int offset, @Param("pageSize") int pageSize);

    int countUser(@Param("q") UserQuery query);

    List<SysUser> listForExport(@Param("q") UserQuery query);

    int insertUser(SysUser user);

    int updateUser(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);

    int updateLoginInfo(@Param("id") Long id, @Param("ip") String ip);

    int updatePassword(@Param("id") Long id, @Param("password") String password, @Param("salt") String salt);

    List<String> selectRoleCodes(@Param("userId") Long userId);

    List<SysRole> selectRolesByUser(@Param("userId") Long userId);

    int countEnabledSuperAdmin();

    int countSuperAdminOfUser(@Param("userId") Long userId);
}
