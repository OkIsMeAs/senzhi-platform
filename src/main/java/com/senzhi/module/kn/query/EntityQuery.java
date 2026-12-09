package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 知识实体查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class EntityQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String entityType;
    private String keyword;
    private String sortField;
    private String sortDir;

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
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
