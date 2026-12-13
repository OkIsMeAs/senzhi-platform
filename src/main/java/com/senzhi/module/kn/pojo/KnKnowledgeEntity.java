package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 知识实体：物种、分类、生境等可被关系引用的对象。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnKnowledgeEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 实体类型：SPECIES 物种、TAXON 分类、HABITAT 生境、OTHER 其他 */
    private String entityType;
    /** 实体名称 */
    private String entityName;
    /** 实体简介 */
    private String intro;
    /** 关联物种主键，可为空 */
    private Long speciesId;
    /** 来源 */
    private String source;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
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
}
