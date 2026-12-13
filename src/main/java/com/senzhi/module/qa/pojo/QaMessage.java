package com.senzhi.module.qa.pojo;

import java.util.Date;
import java.util.List;
import java.io.Serializable;


/**
 * 问答消息。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public class QaMessage implements Serializable {

    private static final long serialVersionUID = 1L;
    /** 主键 */
    private Long id;

    /** 所属会话 */
    private Long sessionId;

    /** USER 用户 / AI 平台 */
    private String msgType;

    /** 消息内容 */
    private String content;

    /** RULE / MODEL，用户消息为空 */
    private String answerMode;

    /** 生成模型名称 */
    private String modelName;

    /** 引用条数 */
    private Integer referenceCount;

    /** 创建人 */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    /** 引用明细，非数据库字段 */
    private List<QaReference> references;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAnswerMode() {
        return answerMode;
    }

    public void setAnswerMode(String answerMode) {
        this.answerMode = answerMode;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Integer getReferenceCount() {
        return referenceCount;
    }

    public void setReferenceCount(Integer referenceCount) {
        this.referenceCount = referenceCount;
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

    public List<QaReference> getReferences() {
        return references;
    }

    public void setReferences(List<QaReference> references) {
        this.references = references;
    }
}
