package com.senzhi.module.wk.service;

import java.util.List;
import java.util.Map;

import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.vo.WkPlanPointVO;

/**
 * 计划点服务。计划点按任务版本管理，调整计划时生成新版本，旧版本保留可追溯。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface WkPlanPointService {

    List<WkPlanPointVO> listByTask(Long taskId, Integer version);

    WkPlanPoint detail(Long id);

    /** 当前版本计划点数量。 */
    int countByTask(Long taskId, Integer version);

    /** 当前版本已到达的计划点数量。 */
    int countReached(Long taskId, Integer version);

    /** 保存单个计划点，仅草稿状态任务可改。 */
    Long savePoint(WkPlanPoint point, Long operatorId);

    /** 覆盖式保存某一版本的全部计划点，仅草稿状态任务可改。 */
    void savePoints(Long taskId, Integer version, List<WkPlanPoint> points, Long operatorId);

    void removePoint(Long id, Long operatorId);

    Map<String, Object> batchRemovePoints(List<Long> ids, Long operatorId);
}
