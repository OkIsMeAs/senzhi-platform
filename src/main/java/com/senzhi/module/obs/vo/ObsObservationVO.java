package com.senzhi.module.obs.vo;

import com.senzhi.module.obs.pojo.ObsObservation;

/**
 * 观察记录展示对象：补记录人、单位、物种、任务与作业区名称。
 * 名称来自其他模块 Service 的只读查询，对方未交付时为空，页面回退显示编号。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
public class ObsObservationVO extends ObsObservation {

    private static final long serialVersionUID = 1L;

    /** 记录人姓名，来自 M1 */
    private String observerName;
    /** 单位名称，来自 M8 */
    private String orgName;
    /** 物种中文名，来自 M2 */
    private String speciesCnName;
    /** 任务编号，来自本模块 wk_task */
    private String taskNo;
    /** 作业区名称，来自 M8 */
    private String workareaName;
    /** 状态中文名 */
    private String statusText;
    /** 来源中文名 */
    private String sourceTypeText;

    public String getObserverName() {
        return observerName;
    }

    public void setObserverName(String observerName) {
        this.observerName = observerName;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getSpeciesCnName() {
        return speciesCnName;
    }

    public void setSpeciesCnName(String speciesCnName) {
        this.speciesCnName = speciesCnName;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public String getWorkareaName() {
        return workareaName;
    }

    public void setWorkareaName(String workareaName) {
        this.workareaName = workareaName;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getSourceTypeText() {
        return sourceTypeText;
    }

    public void setSourceTypeText(String sourceTypeText) {
        this.sourceTypeText = sourceTypeText;
    }
}
