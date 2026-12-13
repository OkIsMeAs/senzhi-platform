package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 批量操作中的单条失败项：对象主键与失败原因，用于前端逐条回显。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class BatchFailure implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 失败记录的主键 */
    private Long id;
    /** 失败原因，直接回显给前端 */
    private String reason;

    public BatchFailure() {
    }

    public BatchFailure(Long id, String reason) {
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
