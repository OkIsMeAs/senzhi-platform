package com.senzhi.module.geo.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.geo.pojo.WorkareaPartition;
import com.senzhi.module.org.query.M8Query;

/**
 * geo 模块，作业分区数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface WorkareaPartitionMapper {
    /**
     * 分区持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<WorkareaPartition> geoPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 分区持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 分区持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    WorkareaPartition geoFind(@Param("id") Long id);

    /**
     * 分区持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    WorkareaPartition geoLock(@Param("id") Long id);

    /**
     * 分区持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoInsert(WorkareaPartition row);

    /**
     * 分区持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoUpdate(WorkareaPartition row);

    /**
     * 分区持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoRemove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 分区持久化操作。
     * @param workareaId 查询或写入参数
     * @return 查询值或影响行数
     */
    List<WorkareaPartition> geoListByWorkarea(@Param("workareaId") Long workareaId);

    /**
     * 分区持久化操作。
     * @param parentPartitionId 查询或写入参数
     * @return 查询值或影响行数
     */
    long geoCountChildren(@Param("parentPartitionId") Long parentPartitionId);
}
