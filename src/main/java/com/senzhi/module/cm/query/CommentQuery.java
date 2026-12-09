package com.senzhi.module.cm.query;

import com.senzhi.common.PageQuery;

/**
 * 评论列表查询条件。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class CommentQuery extends PageQuery {

    /** 所属帖子 */
    private Long postId;

    /** 状态 */
    private String status;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
