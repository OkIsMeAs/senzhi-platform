package com.senzhi.module.geo.pojo;

import java.util.Date;
import java.math.BigDecimal;

/**
 * geo 模块，样线样点持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class SurveySite {
    private Long id;
    private Long workareaId;
    private Long partitionId;
    private String siteNo;
    private String siteName;
    private String siteType;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String geometryJson;
    private Integer sortNo;
    private String status;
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

    /** @return partition_id 字段值 */
    public Long getPartitionId() {
        return partitionId;
    }

    /** @param partitionId partition_id 字段值 */
    public void setPartitionId(Long partitionId) {
        this.partitionId = partitionId;
    }

    /** @return site_no 字段值 */
    public String getSiteNo() {
        return siteNo;
    }

    /** @param siteNo site_no 字段值 */
    public void setSiteNo(String siteNo) {
        this.siteNo = siteNo;
    }

    /** @return site_name 字段值 */
    public String getSiteName() {
        return siteName;
    }

    /** @param siteName site_name 字段值 */
    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    /** @return site_type 字段值 */
    public String getSiteType() {
        return siteType;
    }

    /** @param siteType site_type 字段值 */
    public void setSiteType(String siteType) {
        this.siteType = siteType;
    }

    /** @return longitude 字段值 */
    public BigDecimal getLongitude() {
        return longitude;
    }

    /** @param longitude longitude 字段值 */
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    /** @return latitude 字段值 */
    public BigDecimal getLatitude() {
        return latitude;
    }

    /** @param latitude latitude 字段值 */
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    /** @return geometry_json 字段值 */
    public String getGeometryJson() {
        return geometryJson;
    }

    /** @param geometryJson geometry_json 字段值 */
    public void setGeometryJson(String geometryJson) {
        this.geometryJson = geometryJson;
    }

    /** @return sort_no 字段值 */
    public Integer getSortNo() {
        return sortNo;
    }

    /** @param sortNo sort_no 字段值 */
    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    /** @return status 字段值 */
    public String getStatus() {
        return status;
    }

    /** @param status status 字段值 */
    public void setStatus(String status) {
        this.status = status;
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
