package com.sz.field.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sz.field.dto.TaskQuery;
import com.sz.field.entity.FieldTask;

/**
 * 调查任务 Mapper，对应 field_task 表。任务主状态只由 P6 改写。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Mapper
public interface FieldTaskMapper {

    List<FieldTask> pageTask(@Param("q") TaskQuery query, @Param("orgId") Long orgId,
                             @Param("isAdmin") boolean isAdmin,
                             @Param("offset") int offset, @Param("pageSize") int pageSize);

    int countTask(@Param("q") TaskQuery query, @Param("orgId") Long orgId,
                  @Param("isAdmin") boolean isAdmin);

    FieldTask selectById(@Param("id") Long id);

    int insertTask(FieldTask task);

    int updateTask(FieldTask task);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /** 发布：写入快照并置为 PUBLISHED */
    int publishTask(@Param("id") Long id, @Param("snapshotJson") String snapshotJson);

    int logicDelete(@Param("id") Long id);

    int batchLogicDelete(@Param("ids") List<Long> ids);

    int countByProject(@Param("projectId") Long projectId);

    int countBySubarea(@Param("subareaId") Long subareaId);
}
