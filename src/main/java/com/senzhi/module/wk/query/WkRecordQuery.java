package com.senzhi.module.wk.query;

import com.senzhi.common.PageQuery;

/**
 * 点位执行记录查询条件。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkRecordQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    private Long pointId;
    private Long executorId;
    /** GPS / MANUAL */
    private String recordType;
    /** 是否判定到达，1 到达、0 未到达 */
    private Integer arriveFlag;
    /** 记录时间起（yyyy-MM-dd） */
    private String dateFrom;
    /** 记录时间止（yyyy-MM-dd） */
    private String dateTo;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getPointId() {
        return pointId;
    }

    public void setPointId(Long pointId) {
        this.pointId = pointId;
    }

    public Long getExecutorId() {
        return executorId;
    }

    public void setExecutorId(Long executorId) {
        this.executorId = executorId;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public Integer getArriveFlag() {
        return arriveFlag;
    }

    public void setArriveFlag(Integer arriveFlag) {
        this.arriveFlag = arriveFlag;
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
}
