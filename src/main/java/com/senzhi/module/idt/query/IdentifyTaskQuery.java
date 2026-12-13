package com.senzhi.module.idt.query;

import java.io.Serializable;
import java.util.Date;

import com.senzhi.common.PageQuery;

/**
 * 识别任务列表筛选条件。scope=all 仅管理员可用；createFrom、createTo、mediaType、subType 由服务层换算后填入。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 关键词：任务编号或最高分候选名称 */
    private String keyword;
    /** 任务类型编码 */
    private String taskType;
    /** 任务状态 */
    private String status;
    /** 调用模式 */
    private String callMode;
    /** 提交日期起，yyyy-MM-dd */
    private String dateFrom;
    /** 提交日期止，yyyy-MM-dd */
    private String dateTo;
    /** 数据范围：空为本人，all 为全部 */
    private String scope;
    /** 提交人，非管理员时由服务端强制为本人 */
    private Long submitterId;
    /** 由 taskType 换算 */
    private String mediaType;
    /** 由 taskType 换算 */
    private String subType;
    /** 由 dateFrom 换算，含 */
    private Date createFrom;
    /** 由 dateTo 换算，不含 */
    private Date createTo;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCallMode() {
        return callMode;
    }

    public void setCallMode(String callMode) {
        this.callMode = callMode;
    }

    public String getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
    }

    public String getDateTo() {
        return dateTo;
    }

    public void setDateTo(String dateTo) {
        this.dateTo = dateTo;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public Long getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(Long submitterId) {
        this.submitterId = submitterId;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public Date getCreateFrom() {
        return createFrom;
    }

    public void setCreateFrom(Date createFrom) {
        this.createFrom = createFrom;
    }

    public Date getCreateTo() {
        return createTo;
    }

    public void setCreateTo(Date createTo) {
        this.createTo = createTo;
    }
}
