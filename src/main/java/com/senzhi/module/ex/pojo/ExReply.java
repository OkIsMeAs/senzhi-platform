package com.senzhi.module.ex.pojo;

import java.io.Serializable;
import java.util.Date;

/** 专家答复实体，对应表 ex_reply。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExReply implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键。 */
    private Long id;
    /** 所属问题。 */
    private Long questionId;
    /** 答复专家。 */
    private Long expertId;
    /** 类型：ANSWER 答复、SUPPLEMENT_REQUEST 要求补充。 */
    private String replyType;
    /** 答复内容。 */
    private String content;
    /** 结论物种。 */
    private Long speciesId;
    /** 是否最终答复，0 否、1 是。 */
    private Integer isFinal;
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

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public String getReplyType() {
        return replyType;
    }

    public void setReplyType(String replyType) {
        this.replyType = replyType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public Integer getIsFinal() {
        return isFinal;
    }

    public void setIsFinal(Integer isFinal) {
        this.isFinal = isFinal;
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
