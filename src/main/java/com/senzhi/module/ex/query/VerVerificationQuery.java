package com.senzhi.module.ex.query;

import com.senzhi.common.PageQuery;

/** 复核记录查询条件。 模块：ex　作者：M7　日期：2026-12-08 */
public class VerVerificationQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 对象类型：IDENTIFY / OBSERVATION。 */
    private String targetType;
    /** 被复核对象主键。 */
    private Long targetId;
    /** 复核专家，由 Service 按会话填入。 */
    private Long expertId;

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

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }
}
