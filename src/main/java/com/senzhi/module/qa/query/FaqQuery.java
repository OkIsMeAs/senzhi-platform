package com.senzhi.module.qa.query;

import com.senzhi.common.PageQuery;

/**
 * 样例列表查询条件。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public class FaqQuery extends PageQuery {

    /** 主题 */
    private String topic;

    /** 状态 */
    private String status;

    /** 关键词或问题 */
    private String keyword;

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
