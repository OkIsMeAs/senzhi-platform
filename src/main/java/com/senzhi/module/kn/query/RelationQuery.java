package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 知识关系查询条件。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class RelationQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String subjectType;
    private Long subjectId;
    private String relationType;
    private String auditStatus;

    public String getSubjectType() {
        return subjectType;
    }

    public void setSubjectType(String subjectType) {
        this.subjectType = subjectType;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }
}
