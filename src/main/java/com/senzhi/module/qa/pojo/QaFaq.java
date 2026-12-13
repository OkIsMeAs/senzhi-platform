package com.senzhi.module.qa.pojo;

import java.util.Date;
import java.io.Serializable;


/**
 * 问答样例。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public class QaFaq implements Serializable {

    private static final long serialVersionUID = 1L;
    /** 主键 */
    private Long id;

    /** SPECIES / PHOTO / OBSERVE / PLATFORM */
    private String topic;

    /** 关键词，英文逗号分隔 */
    private String keywords;

    /** 问题模板 */
    private String questionTpl;

    /** 答案模板 */
    private String answerTpl;

    /** 绑定物种 */
    private Long speciesId;

    /** 命中次数 */
    private Integer hitCount;

    /** 排序号 */
    private Integer sortNo;

    /** ENABLED / DISABLED */
    private String status;

    /** 创建人 */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 最后修改人 */
    private Long updateBy;

    /** 最后修改时间 */
    private Date updateTime;

    /** 逻辑删除 */
    private Integer isDeleted;

    /** 绑定物种名称，列表快照 */
    private String speciesName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getQuestionTpl() {
        return questionTpl;
    }

    public void setQuestionTpl(String questionTpl) {
        this.questionTpl = questionTpl;
    }

    public String getAnswerTpl() {
        return answerTpl;
    }

    public void setAnswerTpl(String answerTpl) {
        this.answerTpl = answerTpl;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public Integer getHitCount() {
        return hitCount;
    }

    public void setHitCount(Integer hitCount) {
        this.hitCount = hitCount;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }
}
