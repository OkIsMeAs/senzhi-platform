package com.senzhi.module.kn.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;

/**
 * 物种建议服务：专家提交、管理员审核。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface SuggestService {

    PageResult<KnSpeciesSuggest> page(SuggestQuery query);

    void submit(KnSpeciesSuggest suggest, Long submitterId);

    void audit(Long id, String auditStatus, String auditOpinion, Long auditorId);

    void remove(Long id, Long operatorId);
}
