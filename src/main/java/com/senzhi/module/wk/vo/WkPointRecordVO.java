package com.senzhi.module.wk.vo;

import com.senzhi.module.wk.pojo.WkPointRecord;

/**
 * 点位执行记录展示对象：补计划点编号、名称与执行人姓名。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkPointRecordVO extends WkPointRecord {

    private static final long serialVersionUID = 1L;

    /** 计划点编号 */
    private String pointNo;
    /** 计划点名称 */
    private String pointName;
    /** 计划点到达半径 */
    private Integer radiusM;
    /** 执行人姓名，来自 M1 */
    private String executorName;
    /** 记录类型中文名 */
    private String recordTypeText;

    public String getPointNo() {
        return pointNo;
    }

    public void setPointNo(String pointNo) {
        this.pointNo = pointNo;
    }

    public String getPointName() {
        return pointName;
    }

    public void setPointName(String pointName) {
        this.pointName = pointName;
    }

    public Integer getRadiusM() {
        return radiusM;
    }

    public void setRadiusM(Integer radiusM) {
        this.radiusM = radiusM;
    }

    public String getExecutorName() {
        return executorName;
    }

    public void setExecutorName(String executorName) {
        this.executorName = executorName;
    }

    public String getRecordTypeText() {
        return recordTypeText;
    }

    public void setRecordTypeText(String recordTypeText) {
        this.recordTypeText = recordTypeText;
    }
}
