package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 分类查询条件。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class TaxonQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String keyword;
    private Long parentId;
    private String rank;
    private String status;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
