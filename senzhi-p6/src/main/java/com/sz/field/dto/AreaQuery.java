package com.sz.field.dto;

import com.sz.common.PageQuery;

/**
 * 作业区列表查询条件。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class AreaQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String keyword;
    private String shapeType;
    private String status;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getShapeType() {
        return shapeType;
    }

    public void setShapeType(String shapeType) {
        this.shapeType = shapeType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
