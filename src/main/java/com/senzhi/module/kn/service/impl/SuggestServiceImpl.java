package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.SuggestService;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.mapper.SuggestMapper;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;

/**
 * 建议实现：提交即为待审，审核只处理待审记录。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("suggestService")
public class SuggestServiceImpl implements SuggestService {


    @Autowired
    private SuggestMapper suggestMapper;

    @Autowired
    private SpeciesMapper speciesMapper;


    @Override
    public PageResult<KnSpeciesSuggest> page(SuggestQuery query) {
        SuggestQuery q = query == null ? new SuggestQuery() : query;
        long total = suggestMapper.count(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        return PageResult.of(q, total, suggestMapper.page(q, q.getOffset(), q.getPageSize()));
    }

    @Override
    public void submit(KnSpeciesSuggest suggest, Long submitterId) {
        if (suggest == null || suggest.getSpeciesId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择要建议的物种");
        }
        if (suggest.getSuggestContent() == null || suggest.getSuggestContent().trim().length() < 10) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "建议内容不少于 10 个字，并写明依据");
        }
        if (speciesMapper.detail(suggest.getSpeciesId()) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "物种不存在");
        }
        suggest.setSuggestContent(suggest.getSuggestContent().trim());
        suggest.setSubmitterId(submitterId);
        suggest.setAuditStatus("PENDING");
        suggest.setCreateBy(submitterId);
        suggestMapper.insertSuggest(suggest);
    }

    @Override
    public void audit(Long id, String auditStatus, String auditOpinion, Long auditorId) {
        if (!"APPROVED".equals(auditStatus) && !"REJECTED".equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结果取值不合法");
        }
        int rows = suggestMapper.audit(id, auditStatus, auditOpinion, auditorId);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该建议不存在或已处理");
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        if (suggestMapper.remove(id, operatorId) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "建议不存在");
        }
    }
}
