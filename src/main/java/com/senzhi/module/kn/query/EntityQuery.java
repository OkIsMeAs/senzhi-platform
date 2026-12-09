package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 知识实体查询条件。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class EntityQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private String entityType;
    private String keyword;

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
}
