package com.senzhi.module.cm.query;

import com.senzhi.common.PageQuery;

/**
 * 审核记录查询条件。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class ReviewQuery extends PageQuery {

    /** 对象类型 */
    private String targetType;

    /** 对象主键 */
    private Long targetId;

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }
}
