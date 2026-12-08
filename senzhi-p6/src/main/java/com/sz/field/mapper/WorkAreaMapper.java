package com.sz.field.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sz.field.dto.AreaQuery;
import com.sz.field.entity.WorkArea;

/**
 * 作业区 Mapper，对应 work_area 表。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Mapper
public interface WorkAreaMapper {

    List<WorkArea> pageArea(@Param("q") AreaQuery query, @Param("orgId") Long orgId,
                            @Param("isAdmin") boolean isAdmin,
                            @Param("offset") int offset, @Param("pageSize") int pageSize);

    int countArea(@Param("q") AreaQuery query, @Param("orgId") Long orgId,
                  @Param("isAdmin") boolean isAdmin);

    WorkArea selectById(@Param("id") Long id);

    List<WorkArea> listByOrg(@Param("orgId") Long orgId, @Param("isAdmin") boolean isAdmin,
                             @Param("status") String status);

    int insertArea(WorkArea area);

    int updateArea(WorkArea area);

    int logicDelete(@Param("id") Long id);

    int batchLogicDelete(@Param("ids") List<Long> ids);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int countZone(@Param("areaId") Long areaId);

    int countTask(@Param("areaId") Long areaId);
}
