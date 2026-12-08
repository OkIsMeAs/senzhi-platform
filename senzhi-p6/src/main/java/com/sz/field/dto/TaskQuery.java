package com.sz.field.dto;

import com.sz.common.PageQuery;

/**
 * 任务列表查询条件。单位数据隔离由 Service 强制 org 条件。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class TaskQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String keyword;
    private String status;
    private String execMode;
    private Long areaId;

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

    public String getExecMode() {
        return execMode;
    }

    public void setExecMode(String execMode) {
        this.execMode = execMode;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }
}
