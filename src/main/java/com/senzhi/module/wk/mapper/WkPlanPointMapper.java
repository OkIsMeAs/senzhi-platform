package com.senzhi.module.wk.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.vo.WkPlanPointVO;

/**
 * 计划点 Mapper，对应 wk_plan_point。唯一约束 (task_id, version, point_no)。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Mapper
public interface WkPlanPointMapper {

    List<WkPlanPointVO> listByTask(@Param("taskId") Long taskId, @Param("version") Integer version);

    WkPlanPoint selectById(@Param("id") Long id);

    WkPlanPoint selectByNo(@Param("taskId") Long taskId, @Param("version") Integer version,
                           @Param("pointNo") String pointNo);

    int countByTask(@Param("taskId") Long taskId, @Param("version") Integer version);

    int countByTaskAndStatus(@Param("taskId") Long taskId, @Param("version") Integer version,
                             @Param("status") String status);

    int insertPoint(WkPlanPoint point);

    int batchInsertPoints(@Param("list") List<WkPlanPoint> list);

    int updatePoint(WkPlanPoint point);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);

    /** 批量置状态，用于版本切换时把旧版本点位置为未到达。 */
    int updateStatusByTask(@Param("taskId") Long taskId, @Param("version") Integer version,
                           @Param("status") String status, @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);
}
