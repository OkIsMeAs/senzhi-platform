package com.senzhi.module.org.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

/**
 * org / geo 模块，沿用 V1.3 批量响应字段。
 * @author M8
 * @since 2026-12-08
 */
@Alias("OrgBatchResult")
public final class BatchResult {
    private final int successCount;
    private final int failCount;
    private final List<FailItem> failList;

    /**
     * 汇总逐项执行结果。
     * @param successCount 成功数
     * @param failCount 失败数
     * @param failList 失败详情
     */
    public BatchResult(int successCount, int failCount, List<FailItem> failList) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.failList = failList;
    }

    /** @return 成功数 */
    public int getSuccessCount() {
        return successCount;
    }

    /** @return 失败数 */
    public int getFailCount() {
        return failCount;
    }

    /** @return 失败详情 */
    public List<FailItem> getFailList() {
        return failList;
    }

    /** 单条失败详情。 */
    public static final class FailItem {
        private final Long id;
        private final String reason;

        /**
         * 记录一个移除失败的对象。
         * @param id 业务主键
         * @param reason 失败原因
         */
        public FailItem(Long id, String reason) {
            this.id = id;
            this.reason = reason;
        }

        /** @return 业务主键 */
        public Long getId() {
            return id;
        }

        /** @return 失败原因 */
        public String getReason() {
            return reason;
        }
    }
}
