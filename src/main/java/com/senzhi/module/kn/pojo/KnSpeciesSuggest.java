package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 物种修改建议：专家提交，管理员审核，speciesName 与 submitterName 为展示快照。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnSpeciesSuggest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 被建议的物种主键 */
    private Long speciesId;
    /** 修改建议内容，须写明依据 */
    private String suggestContent;
    /** 提交人主键，一般为专家 */
    private Long submitterId;
    /** 审核状态：PENDING 待审、APPROVED 通过、REJECTED 驳回 */
    private String auditStatus;
    /** 审核人主键 */
    private Long auditBy;
    /** 审核时间 */
    private java.util.Date auditTime;
    /** 审核意见 */
    private String auditOpinion;
    /** 创建人主键 */
    private Long createBy;
    /** 创建时间 */
    private java.util.Date createTime;
    /** 最后修改人主键 */
    private Long updateBy;
    /** 最后修改时间 */
    private java.util.Date updateTime;
    /** 逻辑删除标记：0 未删除、1 已删除 */
    private Integer isDeleted;
    /** 物种中文名，列表关联查询填充，不落库 */
    private String speciesName;
    /** 提交人显示名，服务层填充，不落库 */
    private String submitterName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getSuggestContent() {
        return suggestContent;
    }

    public void setSuggestContent(String suggestContent) {
        this.suggestContent = suggestContent;
    }

    public Long getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(Long submitterId) {
        this.submitterId = submitterId;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Long getAuditBy() {
        return auditBy;
    }

    public void setAuditBy(Long auditBy) {
        this.auditBy = auditBy;
    }

    public java.util.Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(java.util.Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditOpinion() {
        return auditOpinion;
    }

    public void setAuditOpinion(String auditOpinion) {
        this.auditOpinion = auditOpinion;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public java.util.Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(java.util.Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }

    public String getSubmitterName() {
        return submitterName;
    }

    public void setSubmitterName(String submitterName) {
        this.submitterName = submitterName;
    }
}
