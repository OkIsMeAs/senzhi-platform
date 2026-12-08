package com.senzhi.module.geo.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.org.query.M8Query;

/**
 * geo 模块，作业区数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface WorkareaMapper {
    /**
     * 作业区持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<Workarea> geoPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 作业区持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 作业区持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    Workarea geoFind(@Param("id") Long id);

    /**
     * 作业区持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    Workarea geoLock(@Param("id") Long id);

    /**
     * 作业区持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoInsert(Workarea row);

    /**
     * 作业区持久化操作。
     * @param row 查询或写入参数
     * @param expectedVersion 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoUpdate(@Param("row") Workarea row, @Param("expectedVersion") Integer expectedVersion);

    /**
     * 作业区持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @param version 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoRemove(@Param("id") Long id, @Param("operatorId") Long operatorId, @Param("version") Integer version);

    /**
     * 作业区持久化操作。
     * @param orgId 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCountByOrg(@Param("orgId") Long orgId);

    /**
     * 作业区持久化操作。
     * @param projectId 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCountByProject(@Param("projectId") Long projectId);
}
