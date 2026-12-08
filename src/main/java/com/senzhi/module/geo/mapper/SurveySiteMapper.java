package com.senzhi.module.geo.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.geo.pojo.SurveySite;
import com.senzhi.module.org.query.M8Query;

/**
 * geo 模块，样线样点数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface SurveySiteMapper {
    /**
     * 样线样点持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<SurveySite> geoPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 样线样点持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 样线样点持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    SurveySite geoFind(@Param("id") Long id);

    /**
     * 样线样点持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    SurveySite geoLock(@Param("id") Long id);

    /**
     * 样线样点持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoInsert(SurveySite row);

    /**
     * 样线样点持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoUpdate(SurveySite row);

    /**
     * 样线样点持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoRemove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 样线样点持久化操作。
     * @param workareaId 查询或写入参数
     * @return 查询值或影响行数
     */
    List<SurveySite> geoListByWorkarea(@Param("workareaId") Long workareaId);

    /**
     * 样线样点持久化操作。
     * @param partitionId 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCountByPartition(@Param("partitionId") Long partitionId);
}
