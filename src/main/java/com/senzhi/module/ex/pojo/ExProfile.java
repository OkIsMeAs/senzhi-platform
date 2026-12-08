package com.senzhi.module.ex.pojo;

import java.io.Serializable;
import java.util.Date;

/** 专家资料实体，对应表 ex_profile。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键。 */
    private Long id;
    /** 专家账号，唯一约束，一个账号一条。 */
    private Long userId;
    /** 真实姓名。 */
    private String realName;
    /** 所属单位。 */
    private Long orgId;
    /** 职称。 */
    private String titleName;
    /** 擅长领域，分派依据。 */
    private String expertise;
    /** 个人简介。 */
    private String intro;
    /** 资质附件，指向 file_info.id。 */
    private Long certFileId;
    /** 认证状态：PENDING 待审核、APPROVED 已通过、REJECTED 已驳回。 */
    private String status;
    /** 审核人。 */
    private Long auditBy;
    /** 审核时间。 */
    private Date auditTime;
    /** 审核意见。 */
    private String auditOpinion;
    /** 创建人。 */
    private Long createBy;
    /** 创建时间。 */
    private Date createTime;
    /** 最后修改人。 */
    private Long updateBy;
    /** 最后修改时间。 */
    private Date updateTime;
    /** 逻辑删除标记，0 未删除、1 已删除。 */
    private Integer isDeleted;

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

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public Long getCertFileId() {
        return certFileId;
    }

    public void setCertFileId(Long certFileId) {
        this.certFileId = certFileId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getAuditBy() {
        return auditBy;
    }

    public void setAuditBy(Long auditBy) {
        this.auditBy = auditBy;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditOpinion() {
        return auditOpinion;
    }

    public void setAuditOpinion(String auditOpinion) {
        this.auditOpinion = auditOpinion;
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

    public Long getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
