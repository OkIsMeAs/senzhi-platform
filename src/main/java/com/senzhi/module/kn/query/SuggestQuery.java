package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 物种建议查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class SuggestQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 物种主键过滤 */
    private Long speciesId;
    /** 审核状态过滤：PENDING 待审、APPROVED 通过、REJECTED 驳回 */
    private String auditStatus;
    /** 提交人主键过滤 */
    private Long submitterId;
    /** 排序字段，只接受 Mapper 白名单键值 */
    private String sortField;
    /** 排序方向：asc / desc，其余值按默认排序 */
    private String sortDir;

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

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
