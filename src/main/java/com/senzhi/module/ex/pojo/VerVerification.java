package com.senzhi.module.ex.pojo;

import java.io.Serializable;
import java.util.Date;

/** 复核记录实体，对应表 ver_verification。 模块：ex　作者：M7　日期：2026-12-08 */
public class VerVerification implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键。 */
    private Long id;
    /** 对象类型：IDENTIFY 识别结果、OBSERVATION 观察记录。 */
    private String targetType;
    /** 被复核对象主键。 */
    private Long targetId;
    /** 复核专家。 */
    private Long expertId;
    /** 复核前原始结果 JSON，不可覆盖。 */
    private String originSnapshot;
    /** 复核后物种。 */
    private Long verifySpeciesId;
    /** 复核结论：CONFIRM 确认、CORRECT 更正、UNCERTAIN 存疑。 */
    private String verifyResult;
    /** 复核意见。 */
    private String verifyOpinion;
    /** 复核前对象状态。 */
    private String beforeStatus;
    /** 复核后对象状态。 */
    private String afterStatus;
    /** 复核时间。 */
    private Date verifyTime;
    /** 创建人。 */
    private Long createBy;
    /** 创建时间。 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public String getOriginSnapshot() {
        return originSnapshot;
    }

    public void setOriginSnapshot(String originSnapshot) {
        this.originSnapshot = originSnapshot;
    }

    public Long getVerifySpeciesId() {
        return verifySpeciesId;
    }

    public void setVerifySpeciesId(Long verifySpeciesId) {
        this.verifySpeciesId = verifySpeciesId;
    }

    public String getVerifyResult() {
        return verifyResult;
    }

    public void setVerifyResult(String verifyResult) {
        this.verifyResult = verifyResult;
    }

    public String getVerifyOpinion() {
        return verifyOpinion;
    }

    public void setVerifyOpinion(String verifyOpinion) {
        this.verifyOpinion = verifyOpinion;
    }

    public String getBeforeStatus() {
        return beforeStatus;
    }

    public void setBeforeStatus(String beforeStatus) {
        this.beforeStatus = beforeStatus;
    }

    public String getAfterStatus() {
        return afterStatus;
    }

    public void setAfterStatus(String afterStatus) {
        this.afterStatus = afterStatus;
    }

    public Date getVerifyTime() {
        return verifyTime;
    }

    public void setVerifyTime(Date verifyTime) {
        this.verifyTime = verifyTime;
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
