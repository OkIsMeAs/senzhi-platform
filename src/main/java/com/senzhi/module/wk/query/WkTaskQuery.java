package com.senzhi.module.wk.query;

import com.senzhi.common.PageQuery;

/**
 * 任务列表查询条件。排序字段走白名单，不接受前端传入的 orderBy 原文。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkTaskQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 任务编号或名称关键字 */
    private String keyword;
    /** 任务状态 */
    private String status;
    /** 执行方式 */
    private String execType;
    /** 优先级 */
    private String priority;
    /** 作业区 */
    private Long workareaId;
    /** 所属项目 */
    private Long projectId;
    /** 执行人 */
    private Long executorId;
    /** 负责人 */
    private Long leaderId;
    /** 计划开始时间起（yyyy-MM-dd） */
    private String startFrom;
    /** 计划开始时间止（yyyy-MM-dd） */
    private String startTo;
    /** 排序字段，白名单：startTime / createTime / priority */
    private String sortField;
    /** 排序方向，asc / desc */
    private String sortDir;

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

    public String getExecType() {
        return execType;
    }

    public void setExecType(String execType) {
        this.execType = execType;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Long getWorkareaId() {
        return workareaId;
    }

    public void setWorkareaId(Long workareaId) {
        this.workareaId = workareaId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getExecutorId() {
        return executorId;
    }

    public void setExecutorId(Long executorId) {
        this.executorId = executorId;
    }

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public String getStartFrom() {
        return startFrom;
    }

    public void setStartFrom(String startFrom) {
        this.startFrom = startFrom;
    }

    public String getStartTo() {
        return startTo;
    }

    public void setStartTo(String startTo) {
        this.startTo = startTo;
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
