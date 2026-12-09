package com.senzhi.module.wk.service;

import java.util.List;
import java.util.Map;

import com.senzhi.common.PageResult;
import com.senzhi.module.wk.pojo.WkPointRecord;
import com.senzhi.module.wk.query.WkRecordQuery;
import com.senzhi.module.wk.vo.WkPointRecordVO;

/**
 * 点位执行记录服务。现场核验是本模块的核心写入口，方法名 record* 命中事务可写前缀。
 * 流水表只增不删，批量删除接口保留统一列表风格，直接返回成功数 0。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface WkPointRecordService {

    PageResult<WkPointRecordVO> page(WkRecordQuery query);

    List<WkPointRecordVO> listByTask(Long taskId, int limit);

    WkPointRecordVO detail(Long id);

    /**
     * 提交一次点位执行记录：服务端计算与计划点距离并判定是否到达，同步更新计划点状态。
     * distance_m 与 arrive_flag 一律由服务端覆盖，前端不传。
     *
     * @param record     前端提交的执行记录
     * @param operatorId 操作人
     * @return 新记录主键
     */
    Long recordPoint(WkPointRecord record, Long operatorId);

    /** 管理者批准人工补位，把计划点改为已到达。 */
    void auditManual(Long recordId, Long operatorId);

    /** 任务累计照片数，供验收使用。 */
    int sumPhotoByTask(Long taskId);

    /** 计划点执行记录条数。 */
    int countByPoint(Long pointId);

    /** 流水表不提供删除，统一列表风格下返回固定结果。 */
    Map<String, Object> batchRemove(List<Long> ids, Long operatorId);
}
