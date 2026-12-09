package com.senzhi.module.wk.vo;

import java.math.BigDecimal;
import java.util.Date;

import com.senzhi.module.wk.pojo.WkPlanPoint;

/**
 * 计划点展示对象：补执行记录条数与最近一次记录，便于核验与验收查看。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkPlanPointVO extends WkPlanPoint {

    private static final long serialVersionUID = 1L;

    /** 该点执行记录条数 */
    private Integer recordCount;
    /** 最近一次记录时间 */
    private Date lastRecordTime;
    /** 最近一次实测距离（米） */
    private BigDecimal lastDistanceM;
    /** 最近一次记录类型 */
    private String lastRecordType;
    /** 状态中文名 */
    private String statusText;

    public Integer getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(Integer recordCount) {
        this.recordCount = recordCount;
    }

    public Date getLastRecordTime() {
        return lastRecordTime;
    }

    public void setLastRecordTime(Date lastRecordTime) {
        this.lastRecordTime = lastRecordTime;
    }

    public BigDecimal getLastDistanceM() {
        return lastDistanceM;
    }

    public void setLastDistanceM(BigDecimal lastDistanceM) {
        this.lastDistanceM = lastDistanceM;
    }

    public String getLastRecordType() {
        return lastRecordType;
    }

    public void setLastRecordType(String lastRecordType) {
        this.lastRecordType = lastRecordType;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }
}
