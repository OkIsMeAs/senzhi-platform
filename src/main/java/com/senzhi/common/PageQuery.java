package com.senzhi.common;

import java.io.Serializable;

/**
 * 分页与排序基类，所有列表查询对象继承它。pageSize 上限 100。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private int pageNum = 1;
    private int pageSize = 10;
    private String orderBy;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum < 1 ? 1 : pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        if (pageSize < 1) {
            this.pageSize = 10;
        } else if (pageSize > 100) {
            this.pageSize = 100;
        } else {
            this.pageSize = pageSize;
        }
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    /** 计算 LIMIT 偏移量。 */
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
