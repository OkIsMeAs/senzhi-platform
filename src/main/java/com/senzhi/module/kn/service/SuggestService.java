package com.senzhi.module.kn.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;

/**
 * 物种建议服务：专家提交、管理员审核。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface SuggestService {

    /**
     * 分页查询条目建议。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnSpeciesSuggest> page(SuggestQuery query);

    /**
     * 提交条目修改建议，提交后为待审。
     *
     * @param suggest     建议对象
     * @param submitterId 提交人
     */
    void submit(KnSpeciesSuggest suggest, Long submitterId);

    /**
     * 审核条目建议，仅待审记录可处理。
     *
     * @param id           建议主键
     * @param auditStatus  审核结果
     * @param auditOpinion 审核意见
     * @param auditorId    审核人
     */
    void audit(Long id, String auditStatus, String auditOpinion, Long auditorId);

    /**
     * 逻辑删除条目建议。
     *
     * @param id         建议主键
     * @param operatorId 操作人
     */
    void remove(Long id, Long operatorId, boolean canReview);

    /**
     * 批量逻辑删除条目建议，已审核的记录作为审计依据保留并逐条拒绝。
     *
     * @param ids        建议主键集合
     * @param operatorId 操作人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchRemove(List<Long> ids, Long operatorId, boolean canReview);
}
