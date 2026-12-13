package com.senzhi.module.obs.service;

import java.util.List;
import java.util.Map;

import com.senzhi.common.PageResult;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.query.ObservationQuery;
import com.senzhi.module.obs.vo.ObsObservationVO;

/**
 * 观察记录服务。除本模块 CRUD 外，还提供标准文档表3 冻结的三个对外写入入口：
 * createFromIdentify、createFromAudio、updateVerifyStatus。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
public interface ObservationService {

    PageResult<ObsObservationVO> page(ObservationQuery query);

    ObsObservationVO detail(Long id);

    /** 提供给样本中心的任务观察记录，调用方按身份筛选。 */
    List<ObsObservation> listByTask(Long taskId);

    /** 新建或修改观察记录，状态为草稿或需补正时可改。 */
    Long save(ObsObservation observation, Long operatorId);

    /** 草稿提交，状态转为已提交。 */
    void submit(Long id, Long operatorId);

    /** 状态流转：退回补正、通过。 */
    void updateStatus(Long id, String status, Long operatorId);

    void remove(Long id, Long operatorId);

    Map<String, Object> batchRemove(List<Long> ids, Long operatorId);

    List<ObsObservationVO> listForExport(ObservationQuery query);

    /** 关联媒体附件后回写附件数。 */
    void updateMediaCount(Long id, Integer mediaCount, Long operatorId);

    /* ---------------- 对外契约（表3 冻结） ---------------- */

    /**
     * 识图结果转存为观察记录，M3 调用。
     * 复核只改状态，不覆盖识别结论。
     *
     * @param source 观察记录，sourceType 由实现固定为 IDENTIFY
     * @return 新观察记录
     */
    ObsObservation createFromIdentify(ObsObservation source);

    /**
     * 声音识别结果转存为观察记录，M4 调用。
     *
     * @param source 观察记录，sourceType 由实现固定为 AUDIO
     * @return 新观察记录
     */
    ObsObservation createFromAudio(ObsObservation source);

    /**
     * 专家复核回写，M7 调用。
     *
     * @param observationId 观察记录主键
     * @param verifyId      复核记录主键
     * @param status        复核后的状态，取 NEED_FIX 或 APPROVED
     */
    void updateVerifyStatus(Long observationId, Long verifyId, String status);
}
