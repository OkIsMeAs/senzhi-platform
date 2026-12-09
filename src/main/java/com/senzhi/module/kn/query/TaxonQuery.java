package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 分类查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class TaxonQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String keyword;
    private Long parentId;
    private String rank;
    private String status;
    private String sortField;
    private String sortDir;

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
