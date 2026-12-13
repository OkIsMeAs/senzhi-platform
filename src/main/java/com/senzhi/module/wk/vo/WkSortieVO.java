package com.senzhi.module.wk.vo;

import com.senzhi.module.wk.pojo.WkSortie;

/**
 * 无人机架次展示对象：补飞手姓名与状态中文名。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkSortieVO extends WkSortie {

    private static final long serialVersionUID = 1L;

    /** 飞手姓名，来自 M1 */
    private String pilotName;
    /** 任务编号 */
    private String taskNo;
    /** 状态中文名 */
    private String statusText;

    public String getPilotName() {
        return pilotName;
    }

    public void setPilotName(String pilotName) {
        this.pilotName = pilotName;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }
}
