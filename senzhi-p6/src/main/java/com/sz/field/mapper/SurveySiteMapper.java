package com.sz.field.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sz.field.entity.SurveySite;

/**
 * 样线样点 Mapper，对应 survey_site 表。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Mapper
public interface SurveySiteMapper {

    List<SurveySite> listByTask(@Param("taskId") Long taskId);

    SurveySite selectById(@Param("id") Long id);

    int insertSite(SurveySite site);

    int updateSite(SurveySite site);

    int deleteByTask(@Param("taskId") Long taskId);

    int deleteById(@Param("id") Long id);

    int countByTask(@Param("taskId") Long taskId);

    int countByParent(@Param("parentId") Long parentId);
}
