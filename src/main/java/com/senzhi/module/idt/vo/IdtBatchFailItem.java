package com.senzhi.module.idt.vo;

import java.io.Serializable;

/**
 * 批量操作的失败项：主键与原因（5.8 节 failList 的元素）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtBatchFailItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 失败记录主键 */
    private Long id;
    /** 失败原因 */
    private String reason;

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
