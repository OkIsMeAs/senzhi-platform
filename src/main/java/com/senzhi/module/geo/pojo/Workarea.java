package com.senzhi.module.geo.pojo;

import java.util.Date;
import java.math.BigDecimal;

/**
 * geo 模块，作业区持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class Workarea {
    private Long id;
    private String workareaNo;
    private Long orgId;
    private Long projectId;
    private String workareaName;
    private String workareaType;
    private BigDecimal centerLongitude;
    private BigDecimal centerLatitude;
    private String coordSystem;
    private String geometryJson;
    private BigDecimal areaSize;
    private Integer version;
    private String status;
    private String createdFrom;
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

    /** @return workarea_no 字段值 */
    public String getWorkareaNo() {
        return workareaNo;
    }

    /** @param workareaNo workarea_no 字段值 */
    public void setWorkareaNo(String workareaNo) {
        this.workareaNo = workareaNo;
    }

    /** @return org_id 字段值 */
    public Long getOrgId() {
        return orgId;
    }

    /** @param orgId org_id 字段值 */
    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    /** @return project_id 字段值 */
    public Long getProjectId() {
        return projectId;
    }

    /** @param projectId project_id 字段值 */
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    /** @return workarea_name 字段值 */
    public String getWorkareaName() {
        return workareaName;
    }

    /** @param workareaName workarea_name 字段值 */
    public void setWorkareaName(String workareaName) {
        this.workareaName = workareaName;
    }

    /** @return workarea_type 字段值 */
    public String getWorkareaType() {
        return workareaType;
    }

    /** @param workareaType workarea_type 字段值 */
    public void setWorkareaType(String workareaType) {
        this.workareaType = workareaType;
    }

    /** @return center_longitude 字段值 */
    public BigDecimal getCenterLongitude() {
        return centerLongitude;
    }

    /** @param centerLongitude center_longitude 字段值 */
    public void setCenterLongitude(BigDecimal centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    /** @return center_latitude 字段值 */
    public BigDecimal getCenterLatitude() {
        return centerLatitude;
    }

    /** @param centerLatitude center_latitude 字段值 */
    public void setCenterLatitude(BigDecimal centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    /** @return coord_system 字段值 */
    public String getCoordSystem() {
        return coordSystem;
    }

    /** @param coordSystem coord_system 字段值 */
    public void setCoordSystem(String coordSystem) {
        this.coordSystem = coordSystem;
    }

    /** @return geometry_json 字段值 */
    public String getGeometryJson() {
        return geometryJson;
    }

    /** @param geometryJson geometry_json 字段值 */
    public void setGeometryJson(String geometryJson) {
        this.geometryJson = geometryJson;
    }

    /** @return area_size 字段值 */
    public BigDecimal getAreaSize() {
        return areaSize;
    }

    /** @param areaSize area_size 字段值 */
    public void setAreaSize(BigDecimal areaSize) {
        this.areaSize = areaSize;
    }

    /** @return version 字段值 */
    public Integer getVersion() {
        return version;
    }

    /** @param version version 字段值 */
    public void setVersion(Integer version) {
        this.version = version;
    }

    /** @return status 字段值 */
    public String getStatus() {
        return status;
    }

    /** @param status status 字段值 */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return created_from 字段值 */
    public String getCreatedFrom() {
        return createdFrom;
    }

    /** @param createdFrom created_from 字段值 */
    public void setCreatedFrom(String createdFrom) {
        this.createdFrom = createdFrom;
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
