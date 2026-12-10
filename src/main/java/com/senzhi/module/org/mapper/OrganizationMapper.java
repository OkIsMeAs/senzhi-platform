package com.senzhi.module.org.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.org.pojo.Organization;
import com.senzhi.module.org.query.M8Query;

/**
 * org 模块，单位数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface OrganizationMapper {
    /**
     * 单位持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<Organization> orgPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 单位持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 读取表单可选择的启用单位。
     * @param orgIds 授权范围，null 表示不限
     * @return 单位选项
     */
    List<Organization> orgOptions(@Param("orgIds") List<Long> orgIds);

    /**
     * 单位持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    Organization orgFind(@Param("id") Long id);

    /**
     * 单位持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    Organization orgLock(@Param("id") Long id);

    /**
     * 单位持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgInsert(Organization row);

    /**
     * 单位持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgUpdate(Organization row);

    /**
     * 单位持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgRemove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 单位持久化操作。
     * @param parentId 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCountChildren(@Param("parentId") Long parentId);
}
