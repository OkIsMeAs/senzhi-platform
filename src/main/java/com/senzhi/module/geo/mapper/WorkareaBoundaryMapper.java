package com.senzhi.module.geo.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.geo.pojo.WorkareaBoundary;

/**
 * geo 模块，作业区边界版本数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface WorkareaBoundaryMapper {
    /**
     * 边界版本持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoInsert(WorkareaBoundary row);

    /**
     * 边界版本持久化操作。
     * @param workareaId 查询或写入参数
     * @param version 查询或写入参数
     * @return 查询值或影响行数
     */
    WorkareaBoundary geoFindCurrent(@Param("workareaId") Long workareaId, @Param("version") Integer version);

    /**
     * 边界版本持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    int geoSaveRetire(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 边界版本持久化操作。
     * @param workareaId 查询或写入参数
     * @return 查询值或影响行数
     */
    List<WorkareaBoundary> geoListByWorkarea(@Param("workareaId") Long workareaId);
}
