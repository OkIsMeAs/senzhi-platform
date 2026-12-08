package com.sz.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * ★ P1 公共层占位桩：分页结果 pageNum/pageSize/total/pages/list。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int pageNum;
    private int pageSize;
    private long total;
    private int pages;
    private List<T> list;

    public static <T> PageResult<T> of(PageQuery query, long total, List<T> list) {
        PageResult<T> result = new PageResult<T>();
        result.pageNum = query.getPageNum();
        result.pageSize = query.getPageSize();
        result.total = total;
        result.pages = (int) Math.ceil(total * 1.0D / query.getPageSize());
        result.list = list == null ? new ArrayList<T>() : list;
        return result;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}
