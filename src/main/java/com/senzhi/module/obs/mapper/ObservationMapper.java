package com.senzhi.module.obs.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.query.ObservationQuery;
import com.senzhi.module.obs.vo.ObsObservationVO;

/**
 * 观察记录 Mapper，对应 obs_observation。导出允许跨表只读 wk_task（标准文档 1.5 节允许的两处之一）。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
@Mapper
public interface ObservationMapper {

    List<ObsObservationVO> pageObservation(@Param("q") ObservationQuery query, @Param("offset") int offset,
                                           @Param("pageSize") int pageSize);

    int countObservation(@Param("q") ObservationQuery query);

    ObsObservationVO selectVoById(@Param("id") Long id);

    ObsObservation selectById(@Param("id") Long id);
    List<ObsObservation> listByTask(@Param("taskId") Long taskId);

    ObsObservation selectByObsNo(@Param("obsNo") String obsNo);

    List<ObsObservationVO> listForExport(@Param("q") ObservationQuery query, @Param("limit") int limit);

    int countByTask(@Param("taskId") Long taskId);

    /** 生成下一个观察编号用：取当前最大主键。 */
    Long maxId();

    int insertObservation(ObsObservation observation);

    int updateObservation(ObsObservation observation);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);

    /** 专家复核只改状态与复核记录，不覆盖识别结论。 */
    int updateVerify(@Param("id") Long id, @Param("verifyId") Long verifyId, @Param("status") String status,
                     @Param("updateBy") Long updateBy);

    int updateMediaCount(@Param("id") Long id, @Param("mediaCount") Integer mediaCount,
                         @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);
}
