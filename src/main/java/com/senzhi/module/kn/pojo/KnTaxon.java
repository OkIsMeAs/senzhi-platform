package com.senzhi.module.kn.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类节点：界面展示分类树，rank 与 level_no 一一对应。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnTaxon implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 父节点主键，0 表示根节点 */
    private Long parentId;
    /** 分类中文名，同一父节点下不可重名 */
    private String taxonName;
    /** 拉丁学名 */
    private String latinName;
    /** 层级：KINGDOM 界、PHYLUM 门、CLASS 纲、ORDER 目、FAMILY 科、GENUS 属、SPECIES 种 */
    private String rank;
    /** 层级序号 1—7，与 rank 一一对应 */
    private Integer levelNo;
    /** 祖先路径，形如 /1/5/9/，用于展开祖先与统计下级 */
    private String path;
    /** 分类来源 */
    private String source;
    /** 同级排序号，越小越靠前 */
    private Integer sortNo;
    /** 状态：ENABLED 启用、DISABLED 停用 */
    private String status;
    /** 创建人主键 */
    private Long createBy;
    /** 创建时间 */
    private java.util.Date createTime;
    /** 最后修改人主键 */
    private Long updateBy;
    /** 最后修改时间 */
    private java.util.Date updateTime;
    /** 逻辑删除标记：0 未删除、1 已删除 */
    private Integer isDeleted;
    /** 直接子节点数量，由 SQL 子查询填充，供前端判断是否还有下一级 */
    private Integer childCount;
    /** 本节点及所有下级的已发布物种数，仅服务层填充，不落库 */
    private Integer speciesCount;
    /** 子节点，仅树接口填充，不落库 */
    private List<KnTaxon> children = new ArrayList<KnTaxon>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getTaxonName() {
        return taxonName;
    }

    public void setTaxonName(String taxonName) {
        this.taxonName = taxonName;
    }

    public String getLatinName() {
        return latinName;
    }

    public void setLatinName(String latinName) {
        this.latinName = latinName;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public Integer getLevelNo() {
        return levelNo;
    }

    public void setLevelNo(Integer levelNo) {
        this.levelNo = levelNo;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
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

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public java.util.Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(java.util.Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getChildCount() {
        return childCount;
    }

    public void setChildCount(Integer childCount) {
        this.childCount = childCount;
    }

    public List<KnTaxon> getChildren() {
        return children;
    }

    public void setChildren(List<KnTaxon> children) {
        this.children = children;
    }

    public Integer getSpeciesCount() {
        return speciesCount;
    }

    public void setSpeciesCount(Integer speciesCount) {
        this.speciesCount = speciesCount;
    }
}
