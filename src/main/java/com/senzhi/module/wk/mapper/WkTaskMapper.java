package com.senzhi.module.wk.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.query.WkTaskQuery;
import com.senzhi.module.wk.vo.WkTaskVO;

/**
 * 野外任务 Mapper，对应 wk_task。统计列只聚合本模块的 wk_plan_point、wk_point_record、obs_observation，
 * 不直连其他成员的数据表。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Mapper
public interface WkTaskMapper {

    List<WkTaskVO> pageTask(@Param("q") WkTaskQuery query, @Param("offset") int offset,
                            @Param("pageSize") int pageSize);

    int countTask(@Param("q") WkTaskQuery query);

    WkTaskVO selectVoById(@Param("id") Long id);

    WkTask selectById(@Param("id") Long id);

    WkTask selectByTaskNo(@Param("taskNo") String taskNo);

    List<WkTaskVO> listForExport(@Param("q") WkTaskQuery query, @Param("limit") int limit);

    /** 区域任务数，供 M8 与 M1 调用。 */
    int countByWorkarea(@Param("workareaId") Long workareaId);

    /** 区域任务列表，供 M8 与 M1 调用。 */
    List<WkTask> listByWorkarea(@Param("workareaId") Long workareaId, @Param("limit") int limit);

    /** 执行人待办任务，供移动端任务页使用。 */
    List<WkTaskVO> listByExecutor(@Param("executorId") Long executorId, @Param("statuses") List<String> statuses,
                                  @Param("limit") int limit);

    int insertTask(WkTask task);

    int updateTask(WkTask task);

    /** 状态流转，带 version 乐观锁；影响 0 行表示版本已变更。 */
    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("updateBy") Long updateBy, @Param("version") Integer version);

    /** 分派执行人，带 version 乐观锁。 */
    int updateExecutor(@Param("id") Long id, @Param("executorId") Long executorId,
                       @Param("updateBy") Long updateBy, @Param("version") Integer version);

    /** 发布时写入范围快照，之后不再改写，带 version 乐观锁。 */
    int updateScope(@Param("id") Long id, @Param("scopeJson") String scopeJson,
                    @Param("updateBy") Long updateBy, @Param("version") Integer version);

    /** 调整计划时递增版本号，带原版本号做乐观锁。 */
    int updateVersion(@Param("id") Long id, @Param("oldVersion") Integer oldVersion,
                      @Param("newVersion") Integer newVersion, @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);
}
