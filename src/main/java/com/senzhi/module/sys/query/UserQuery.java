package com.senzhi.module.sys.query;

import com.senzhi.common.PageQuery;

/**
 * 用户列表查询条件。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public class UserQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 登录名、姓名、学号模糊匹配 */
    private String keyword;
    /** ENABLED / DISABLED */
    private String status;
    /** 单位 */
    private Long orgId;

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

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }
}
