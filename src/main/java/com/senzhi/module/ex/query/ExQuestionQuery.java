package com.senzhi.module.ex.query;

import com.senzhi.common.PageQuery;

/** 专家问题列表查询条件。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExQuestionQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 状态筛选，取值见状态字典。 */
    private String status;
    /** 来源类型筛选：CHAT / IDENTIFY / AUDIO / COMMON。 */
    private String sourceType;
    /** 标题或编号关键字，模糊匹配。 */
    private String keyword;
    /** 是否只看公开问题，1 是、0 否、null 不限。 */
    private Integer isPublic;
    /** 数据范围：mine 我的提问、expert 分派给我的、pool 待分配、all 全部（仅管理员）。 */
    private String scope;
    /** 由 Service 根据会话填入，不接收前端传值。 */
    private Long askerId;
    /** 由 Service 根据会话填入，不接收前端传值。 */
    private Long expertId;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public Long getAskerId() {
        return askerId;
    }

    public void setAskerId(Long askerId) {
        this.askerId = askerId;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }
}
