package com.sz.field.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量操作结果：successCount / failCount / failList。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class BatchResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private int successCount;
    private int failCount;
    private List<FailItem> failList = new ArrayList<FailItem>();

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

    public List<FailItem> getFailList() {
        return failList;
    }

    public void setFailList(List<FailItem> failList) {
        this.failList = failList;
    }

    public static class FailItem implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;
        private String reason;

        public FailItem() {
        }

        public FailItem(Long id, String reason) {
            this.id = id;
            this.reason = reason;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
