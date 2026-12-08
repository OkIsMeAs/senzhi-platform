package com.senzhi.module.geo.pojo;

import java.util.Date;

/**
 * geo 模块，作业区边界版本持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class WorkareaBoundary {
    private Long id;
    private Long workareaId;
    private Integer version;
    private String geometryJson;
    private Integer vertexCount;
    private Long changedBy;
    private String changeReason;
    private Boolean isCurrent;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
    private Boolean isDeleted;

    /** @return id 字段值 */
    public Long getId() {
        return id;
    }

    /** @param id id 字段值 */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return workarea_id 字段值 */
    public Long getWorkareaId() {
        return workareaId;
    }

    /** @param workareaId workarea_id 字段值 */
    public void setWorkareaId(Long workareaId) {
        this.workareaId = workareaId;
    }

    /** @return version 字段值 */
    public Integer getVersion() {
        return version;
    }

    /** @param version version 字段值 */
    public void setVersion(Integer version) {
        this.version = version;
    }

    /** @return geometry_json 字段值 */
    public String getGeometryJson() {
        return geometryJson;
    }

    /** @param geometryJson geometry_json 字段值 */
    public void setGeometryJson(String geometryJson) {
        this.geometryJson = geometryJson;
    }

    /** @return vertex_count 字段值 */
    public Integer getVertexCount() {
        return vertexCount;
    }

    /** @param vertexCount vertex_count 字段值 */
    public void setVertexCount(Integer vertexCount) {
        this.vertexCount = vertexCount;
    }

    /** @return changed_by 字段值 */
    public Long getChangedBy() {
        return changedBy;
    }

    /** @param changedBy changed_by 字段值 */
    public void setChangedBy(Long changedBy) {
        this.changedBy = changedBy;
    }

    /** @return change_reason 字段值 */
    public String getChangeReason() {
        return changeReason;
    }

    /** @param changeReason change_reason 字段值 */
    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    /** @return is_current 字段值 */
    public Boolean getIsCurrent() {
        return isCurrent;
    }

    /** @param isCurrent is_current 字段值 */
    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    /** @return create_by 字段值 */
    public Long getCreateBy() {
        return createBy;
    }

    /** @param createBy create_by 字段值 */
    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    /** @return create_time 字段值 */
    public Date getCreateTime() {
        return createTime;
    }

    /** @param createTime create_time 字段值 */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /** @return update_by 字段值 */
    public Long getUpdateBy() {
        return updateBy;
    }

    /** @param updateBy update_by 字段值 */
    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    /** @return update_time 字段值 */
    public Date getUpdateTime() {
        return updateTime;
    }

    /** @param updateTime update_time 字段值 */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /** @return is_deleted 字段值 */
    public Boolean getIsDeleted() {
        return isDeleted;
    }

    /** @param isDeleted is_deleted 字段值 */
    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
}
