package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 物种列表查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class SpeciesQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private boolean publishedOnly;

    public boolean isPublishedOnly() {
        return publishedOnly;
    }

    public void setPublishedOnly(boolean publishedOnly) {
        this.publishedOnly = publishedOnly;
    }
    private String keyword;
    private String category;
    private String habitat;
    private Long taxonId;
    private String auditStatus;
    private Integer isRecommend;
    private Long maintainerId;
    private String sortField;
    private String sortDir;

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

    public String getHabitat() {
        return habitat;
    }

    public void setHabitat(String habitat) {
        this.habitat = habitat;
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
