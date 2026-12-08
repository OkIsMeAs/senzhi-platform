package com.senzhi.module.sys.query;

import com.senzhi.common.PageQuery;

/**
 * 公告列表查询条件。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public class NoticeQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String keyword;
    private String status;
    private String scope;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }
}
