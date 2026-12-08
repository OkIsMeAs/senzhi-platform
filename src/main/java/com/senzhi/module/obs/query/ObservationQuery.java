package com.senzhi.module.obs.query;

import com.senzhi.common.PageQuery;

/**
 * 观察记录查询条件。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
public class ObservationQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 观察编号、物种暂定名或备注关键字 */
    private String keyword;
    /** DRAFT / SUBMITTED / NEED_FIX / APPROVED */
    private String status;
    /** FIELD / IDENTIFY / AUDIO */
    private String sourceType;
    /** PENDING / IDENTIFIED */
    private String identifyStatus;
    private Long taskId;
    private Long workareaId;
    private Long speciesId;
    private Long observerId;
    private Long orgId;
    /** 是否公开，1 公开、0 不公开 */
    private Integer isPublic;
    /** 观察时间起（yyyy-MM-dd） */
    private String dateFrom;
    /** 观察时间止（yyyy-MM-dd） */
    private String dateTo;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getIdentifyStatus() {
        return identifyStatus;
    }

    public void setIdentifyStatus(String identifyStatus) {
        this.identifyStatus = identifyStatus;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getWorkareaId() {
        return workareaId;
    }

    public void setWorkareaId(Long workareaId) {
        this.workareaId = workareaId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public Long getObserverId() {
        return observerId;
    }

    public void setObserverId(Long observerId) {
        this.observerId = observerId;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public String getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
    }

    public String getDateTo() {
        return dateTo;
    }

    public void setDateTo(String dateTo) {
        this.dateTo = dateTo;
    }
}
