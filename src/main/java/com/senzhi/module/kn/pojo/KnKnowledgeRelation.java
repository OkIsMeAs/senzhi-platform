package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 知识关系：主体—关系—客体三元组，subjectName/objectName 为展示快照。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnKnowledgeRelation implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 主体类型：SPECIES 物种、TAXON 分类、ENTITY 知识实体、OBSERVATION 观察记录 */
    private String subjectType;
    /** 主体主键 */
    private Long subjectId;
    /** 关系类型：FOOD 食物、HABITAT 生境、CLASSIFY 分类、ECOLOGY 生态 */
    private String relationType;
    /** 客体类型：ENTITY 知识实体、TAXON 分类、OBSERVATION 观察记录 */
    private String objectType;
    /** 客体主键 */
    private Long objectId;
    /** 关系说明 */
    private String description;
    /** 来源 */
    private String source;
    /** 审核状态：PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回 */
    private String auditStatus;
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
    /** 主体名称，服务层填充，用于列表与图谱展示 */
    private String subjectName;
    /** 客体名称，服务层填充，用于列表与图谱展示 */
    private String objectName;
    /** 客体简介，图谱节点面板展示 */
    private String objectIntro;
    /** 客体来源，图谱节点面板展示 */
    private String objectSource;

    public String getObjectIntro() {
        return objectIntro;
    }

    public void setObjectIntro(String objectIntro) {
        this.objectIntro = objectIntro;
    }

    public String getObjectSource() {
        return objectSource;
    }

    public void setObjectSource(String objectSource) {
        this.objectSource = objectSource;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubjectType() {
        return subjectType;
    }

    public void setSubjectType(String subjectType) {
        this.subjectType = subjectType;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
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

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
