package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 物种建议查询条件。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class SuggestQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private Long speciesId;
    private String auditStatus;
    private Long submitterId;

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Long getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(Long submitterId) {
        this.submitterId = submitterId;
    }
}
