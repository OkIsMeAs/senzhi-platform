package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 我的收藏查询条件，userId 由服务端从会话写入，不接受前端传入。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class FavoriteQuery extends PageQuery {

    private static final long serialVersionUID = 1L;
    private Long userId;
    private String sortField;
    private String sortDir;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
