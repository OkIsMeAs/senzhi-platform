package com.senzhi.module.cm.pojo;

import java.util.Date;
import java.io.Serializable;


/**
 * 审核记录，留痕不可改。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class CmReview implements Serializable {

    private static final long serialVersionUID = 1L;
    /** 主键 */
    private Long id;

    /** POST / COMMENT / REPORT */
    private String targetType;

    /** 对象主键 */
    private Long targetId;

    /** 审核人 */
    private Long reviewerId;

    /** PASS / RETURN / OFFLINE */
    private String result;

    /** 审核意见 */
    private String opinion;

    /** 审核时间 */
    private Date reviewTime;

    /** 创建人 */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 审核人显示名，列表快照 */
    private String reviewerName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Long reviewerId) {
        this.reviewerId = reviewerId;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOpinion() {
        return opinion;
    }

    public void setOpinion(String opinion) {
        this.opinion = opinion;
    }

    public Date getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(Date reviewTime) {
        this.reviewTime = reviewTime;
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

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }
}
