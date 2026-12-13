package com.senzhi.module.ex.pojo;

import java.io.Serializable;
import java.util.Date;

/** 专家问题实体，对应表 ex_question。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键。 */
    private Long id;
    /** 问题编号，唯一，形如 Q-20261208-001。 */
    private String questionNo;
    /** 提问人。 */
    private Long askerId;
    /** 来源类型：CHAT 问答转接、IDENTIFY 识图求证、AUDIO 音频求证、COMMON 直接提问。 */
    private String sourceType;
    /** 来源会话、识别任务或样本主键。 */
    private Long sourceId;
    /** 涉及物种。 */
    private Long speciesId;
    /** 问题标题。 */
    private String title;
    /** 问题描述。 */
    private String content;
    /** 所属单位，用于单位内可见控制。 */
    private Long orgId;
    /** 状态：见类注释里的六态流转。 */
    private String status;
    /** 受理专家，指向 sys_user.id。 */
    private Long expertId;
    /** 分派人。 */
    private Long assignBy;
    /** 分派时间。 */
    private Date assignTime;
    /** 接收时间。 */
    private Date acceptTime;
    /** 关闭时间。 */
    private Date closeTime;
    /** 是否公开，0 否、1 是；公开后才能进首页与社区。 */
    private Integer isPublic;
    /** 最终答复，指向 ex_reply.id。 */
    private Long answerId;
    /** 创建人。 */
    private Long createBy;
    /** 创建时间。 */
    private Date createTime;
    /** 最后修改人。 */
    private Long updateBy;
    /** 最后修改时间。 */
    private Date updateTime;
    /** 逻辑删除标记。 */
    private Integer isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionNo() {
        return questionNo;
    }

    public void setQuestionNo(String questionNo) {
        this.questionNo = questionNo;
    }

    public Long getAskerId() {
        return askerId;
    }

    public void setAskerId(Long askerId) {
        this.askerId = askerId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public Long getAssignBy() {
        return assignBy;
    }

    public void setAssignBy(Long assignBy) {
        this.assignBy = assignBy;
    }

    public Date getAssignTime() {
        return assignTime;
    }

    public void setAssignTime(Date assignTime) {
        this.assignTime = assignTime;
    }

    public Date getAcceptTime() {
        return acceptTime;
    }

    public void setAcceptTime(Date acceptTime) {
        this.acceptTime = acceptTime;
    }

    public Date getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(Date closeTime) {
        this.closeTime = closeTime;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
