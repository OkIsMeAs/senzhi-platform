package com.senzhi.module.cm.query;

import com.senzhi.common.PageQuery;

/**
 * 帖子列表查询条件。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public class PostQuery extends PageQuery {

    /** 作者 */
    private Long authorId;

    /** 分类 */
    private String category;

    /** 状态 */
    private String status;

    /** 标题或正文关键词 */
    private String keyword;

    /** 是否精选 */
    private Integer isFeatured;

    /** 是否只看已发布，前台列表用 */
    private Boolean onlyPublished;

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public Integer getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Integer isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getOnlyPublished() {
        return onlyPublished;
    }

    public void setOnlyPublished(Boolean onlyPublished) {
        this.onlyPublished = onlyPublished;
    }
}
