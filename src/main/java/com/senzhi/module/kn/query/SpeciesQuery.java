package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 物种列表查询条件。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class SpeciesQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String keyword;
    private String category;
    private Long taxonId;
    private String auditStatus;
    private Integer isRecommend;
    private Long maintainerId;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getTaxonId() {
        return taxonId;
    }

    public void setTaxonId(Long taxonId) {
        this.taxonId = taxonId;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public Long getMaintainerId() {
        return maintainerId;
    }

    public void setMaintainerId(Long maintainerId) {
        this.maintainerId = maintainerId;
    }
}
