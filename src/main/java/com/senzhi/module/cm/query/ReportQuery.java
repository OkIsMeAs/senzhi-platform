package com.senzhi.module.cm.query;

import com.senzhi.common.PageQuery;

/**
 * 举报列表查询条件。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class ReportQuery extends PageQuery {

    /** 对象类型 */
    private String targetType;

    /** 处理状态 */
    private String status;

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
