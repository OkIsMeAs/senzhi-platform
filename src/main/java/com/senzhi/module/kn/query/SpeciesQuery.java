package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 物种列表查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class SpeciesQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 是否附加目录可见性条件（分类启用且无停用祖先），浏览端固定为 true；审核状态另由 auditStatus 控制 */
    private boolean publishedOnly;
    /** 关键词模糊搜索，匹配中文名、学名或物种编号 */
    private String keyword;
    /** 类别过滤：ANIMAL 动物、PLANT 植物 */
    private String category;
    /** 生境模糊搜索 */
    private String habitat;
    /** 分类节点过滤，命中该节点及其所有下级（SQL 用 path 前缀匹配） */
    private Long taxonId;
    /** 审核状态过滤：DRAFT/PENDING/PUBLISHED/REJECTED；浏览端强制 PUBLISHED */
    private String auditStatus;
    /** 首页推荐标志过滤：1 推荐、0 不推荐 */
    private Integer isRecommend;
    /** 维护专家主键过滤 */
    private Long maintainerId;
    /** 排序字段，只接受 Mapper 白名单键值（cnName、createTime、updateTime 等） */
    private String sortField;
    /** 排序方向：asc / desc，其余值按默认排序 */
    private String sortDir;

    public boolean isPublishedOnly() {
        return publishedOnly;
    }

    public void setPublishedOnly(boolean publishedOnly) {
        this.publishedOnly = publishedOnly;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getHabitat() {
        return habitat;
    }

    public void setHabitat(String habitat) {
        this.habitat = habitat;
    }

    public Long getTaxonId() {
        return taxonId;
    }

    public void setTaxonId(Long taxonId) {
        this.taxonId = taxonId;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public Long getMaintainerId() {
        return maintainerId;
    }

    public void setMaintainerId(Long maintainerId) {
        this.maintainerId = maintainerId;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
