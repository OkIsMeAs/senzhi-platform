package com.senzhi.module.ex.query;

import com.senzhi.common.PageQuery;

/** 专家资料列表查询条件（管理员审核列表用）。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExProfileQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 认证状态筛选。 */
    private String status;
    /** 姓名或擅长领域关键字。 */
    private String keyword;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
