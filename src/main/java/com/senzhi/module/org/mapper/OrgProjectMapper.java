package com.senzhi.module.org.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.org.pojo.OrgProject;
import com.senzhi.module.org.query.M8Query;

/**
 * org 模块，调查项目数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface OrgProjectMapper {
    /**
     * 项目持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<OrgProject> orgPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 项目持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 项目持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    OrgProject orgFind(@Param("id") Long id);

    /**
     * 项目持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    OrgProject orgLock(@Param("id") Long id);

    /**
     * 项目持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgInsert(OrgProject row);

    /**
     * 项目持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgUpdate(OrgProject row);

    /**
     * 项目持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgRemove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 项目持久化操作。
     * @param orgId 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCountByOrg(@Param("orgId") Long orgId);

    /**
     * 项目持久化操作。
     * @param orgId 查询或写入参数
     * @param userId 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCountLeader(@Param("orgId") Long orgId, @Param("userId") Long userId);
}
