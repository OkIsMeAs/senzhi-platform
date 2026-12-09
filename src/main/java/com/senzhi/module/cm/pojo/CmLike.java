package com.senzhi.module.cm.pojo;

import java.util.Date;
import java.io.Serializable;


/**
 * 帖子点赞。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class CmLike implements Serializable {

    private static final long serialVersionUID = 1L;
    /** 主键 */
    private Long id;

    /** 帖子 */
    private Long postId;

    /** 点赞人 */
    private Long userId;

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

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
