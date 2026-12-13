package com.senzhi.module.idt.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量操作结果，字段固定为 successCount、failCount、failList（5.8 节）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtBatchResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 成功条数 */
    private int successCount;
    /** 失败条数 */
    private int failCount;
    /** 失败明细 */
    private List<IdtBatchFailItem> failList = new ArrayList<IdtBatchFailItem>();

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public List<IdtBatchFailItem> getFailList() {
        return failList;
    }

    public void setFailList(List<IdtBatchFailItem> failList) {
        this.failList = failList;
    }
}
