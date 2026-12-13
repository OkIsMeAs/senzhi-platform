package com.senzhi.module.wk.query;

import com.senzhi.common.PageQuery;

/**
 * 验收记录查询条件。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkAcceptQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    /** PASS / FAIL */
    private String checkResult;
    /** 仅看未验收（check_result 为空） */
    private Integer pendingOnly;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getCheckResult() {
        return checkResult;
    }

    public void setCheckResult(String checkResult) {
        this.checkResult = checkResult;
    }

    public Integer getPendingOnly() {
        return pendingOnly;
    }

    public void setPendingOnly(Integer pendingOnly) {
        this.pendingOnly = pendingOnly;
    }
}
