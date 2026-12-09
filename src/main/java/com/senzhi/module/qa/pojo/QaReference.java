package com.senzhi.module.qa.pojo;

import java.util.Date;
import java.io.Serializable;


/**
 * 回答引用。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public class QaReference implements Serializable {

    private static final long serialVersionUID = 1L;
    /** 主键 */
    private Long id;

    /** 被引用的回答消息 */
    private Long messageId;

    /** SPECIES / KNOWLEDGE / FAQ */
    private String refType;

    /** 引用对象主键 */
    private Long refId;

    /** 引用对象名称快照 */
    private String refName;

    /** 引用片段 */
    private String snippet;

    /** 创建人 */
    private Long createBy;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public String getRefType() {
        return refType;
    }

    public void setRefType(String refType) {
        this.refType = refType;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public String getRefName() {
        return refName;
    }

    public void setRefName(String refName) {
        this.refName = refName;
    }

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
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
}
