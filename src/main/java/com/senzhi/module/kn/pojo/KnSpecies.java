package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 物种档案：category 分动物/植物，audit_status 控制发布，taxonName 为列表展示用的分类名快照。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class KnSpecies implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 平台物种编号，唯一，形如 SP-0001 */
    private String speciesNo;
    /** 所属“种”级分类节点主键 */
    private Long taxonId;
    /** 中文名 */
    private String cnName;
    /** 学名 */
    private String latinName;
    /** 类别：ANIMAL 动物、PLANT 植物 */
    private String category;
    /** 生境 */
    private String habitat;
    /** 形态特征 */
    private String morphology;
    /** 物种简介 */
    private String intro;
    /** 保护等级，仅有明确来源时填写 */
    private String protectionLevel;
    /** 资料来源 */
    private String source;
    /** 审核状态：DRAFT 草稿、PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回 */
    private String auditStatus;
    /** 首页推荐标志：1 推荐、0 不推荐 */
    private Integer isRecommend;
    /** 推荐排序号，升序 */
    private Integer recommendSort;
    /** 维护专家主键 */
    private Long maintainerId;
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
    /** 所属分类名称，列表 SQL 关联带出，不落库 */
    private String taxonName;
    /** 所属分类节点对象，不落库 */
    private KnTaxon taxon;

    public KnTaxon getTaxon() {
        return taxon;
    }

    public void setTaxon(KnTaxon taxon) {
        this.taxon = taxon;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSpeciesNo() {
        return speciesNo;
    }

    public void setSpeciesNo(String speciesNo) {
        this.speciesNo = speciesNo;
    }

    public Long getTaxonId() {
        return taxonId;
    }

    public void setTaxonId(Long taxonId) {
        this.taxonId = taxonId;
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

    public String getHabitat() {
        return habitat;
    }

    public void setHabitat(String habitat) {
        this.habitat = habitat;
    }

    public String getMorphology() {
        return morphology;
    }

    public void setMorphology(String morphology) {
        this.morphology = morphology;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getProtectionLevel() {
        return protectionLevel;
    }

    public void setProtectionLevel(String protectionLevel) {
        this.protectionLevel = protectionLevel;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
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

    public Integer getRecommendSort() {
        return recommendSort;
    }

    public void setRecommendSort(Integer recommendSort) {
        this.recommendSort = recommendSort;
    }

    public Long getMaintainerId() {
        return maintainerId;
    }

    public void setMaintainerId(Long maintainerId) {
        this.maintainerId = maintainerId;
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

    public String getTaxonName() {
        return taxonName;
    }

    public void setTaxonName(String taxonName) {
        this.taxonName = taxonName;
    }
}
