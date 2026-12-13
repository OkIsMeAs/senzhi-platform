package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 物种收藏：唯一约束 (user_id, species_id)，取消收藏为物理删除。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnSpeciesFavorite implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 收藏人主键，与 speciesId 组合唯一 */
    private Long userId;
    /** 物种主键 */
    private Long speciesId;
    /** 创建人主键 */
    private Long createBy;
    /** 收藏时间 */
    private java.util.Date createTime;
    /** 物种中文名，关联查询带出，不落库 */
    private String cnName;
    /** 物种学名，关联查询带出，不落库 */
    private String latinName;
    /** 物种类别，关联查询带出，不落库 */
    private String category;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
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

    public String getCnName() {
        return cnName;
    }

    public void setCnName(String cnName) {
        this.cnName = cnName;
    }

    public String getLatinName() {
        return latinName;
    }

    public void setLatinName(String latinName) {
        this.latinName = latinName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
