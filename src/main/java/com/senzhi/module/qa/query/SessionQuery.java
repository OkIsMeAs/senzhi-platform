package com.senzhi.module.qa.query;

import com.senzhi.common.PageQuery;

/**
 * 会话列表查询条件。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public class SessionQuery extends PageQuery {

    /** 提问用户 */
    private Long userId;

    /** 会话状态 */
    private String status;

    /** 标题关键词 */
    private String keyword;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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
