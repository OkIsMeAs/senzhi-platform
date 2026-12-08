package com.sz.field.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sz.field.entity.SubArea;

/**
 * 作业分区 Mapper，对应 sub_area 表。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Mapper
public interface SubAreaMapper {

    List<SubArea> listByArea(@Param("areaId") Long areaId, @Param("status") String status);

    SubArea selectById(@Param("id") Long id);

    int insertSubArea(SubArea subArea);

    int updateSubArea(SubArea subArea);

    int deleteById(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int countTask(@Param("subareaId") Long subareaId);
}
