package com.senzhi.module.msg.query;

import com.senzhi.common.PageQuery;

/**
 * 通知列表查询条件。
 * 模块：msg　作者：M5　日期：2026-12-09
 */
public class NotificationQuery extends PageQuery {

    /** 接收人 */
    private Long receiverId;

    /** 是否已读 */
    private Integer isRead;

    /** 业务类型 */
    private String bizType;

    /** 标题关键词 */
    private String keyword;

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getIsRead() {
        return isRead;
    }

    public void setIsRead(Integer isRead) {
        this.isRead = isRead;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
