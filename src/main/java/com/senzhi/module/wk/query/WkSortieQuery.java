package com.senzhi.module.wk.query;

import com.senzhi.common.PageQuery;

/**
 * 无人机架次查询条件。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkSortieQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String status;
    private Long pilotId;
    /** 架次号或无人机编号关键字 */
    private String keyword;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getPilotId() {
        return pilotId;
    }

    public void setPilotId(Long pilotId) {
        this.pilotId = pilotId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
