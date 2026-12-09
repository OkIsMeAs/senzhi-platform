package com.senzhi.module.wk.vo;

import com.senzhi.module.wk.pojo.WkAcceptance;

/**
 * 验收记录展示对象：补提交人、验收人姓名与结论中文名。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkAcceptanceVO extends WkAcceptance {

    private static final long serialVersionUID = 1L;

    /** 提交人姓名，来自 M1 */
    private String submitterName;
    /** 验收人姓名，来自 M1 */
    private String checkerName;
    /** 任务编号 */
    private String taskNo;
    /** 结论中文名 */
    private String checkResultText;

    public String getSubmitterName() {
        return submitterName;
    }

    public void setSubmitterName(String submitterName) {
        this.submitterName = submitterName;
    }

    public String getCheckerName() {
        return checkerName;
    }

    public void setCheckerName(String checkerName) {
        this.checkerName = checkerName;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public String getCheckResultText() {
        return checkResultText;
    }

    public void setCheckResultText(String checkResultText) {
        this.checkResultText = checkResultText;
    }
}
