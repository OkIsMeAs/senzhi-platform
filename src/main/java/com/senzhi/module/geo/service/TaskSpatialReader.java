package com.senzhi.module.geo.service;

/**
 * geo 模块，调用 M9 任务 Service 的只读端口。
 * @author M8
 * @since 2026-12-08
 */
public interface TaskSpatialReader {
    /**
     * 通过 WkTaskService.countByWorkarea 取得唯一任务口径。
     * @param workareaId 作业区主键
     * @return 关联任务数
     */
    long countByWorkarea(Long workareaId);

    /**
     * 判断是否存在需要继续关联此范围的任务或执行记录。
     * @param workareaId 作业区主键
     * @param partitionId 分区主键，为空时按整个作业区判断
     * @return 是否存在关联
     */
    boolean hasReferences(Long workareaId, Long partitionId);

    /**
     * 读取已发布任务 scope_json 中的执行范围，禁止用现行作业区边界替换。
     * @param taskId 任务主键
     * @return 冻结边界 JSON，任务不存在或未发布时为空
     */
    String findPublishedBoundary(Long taskId);
}
