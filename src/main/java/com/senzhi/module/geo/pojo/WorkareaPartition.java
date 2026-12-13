package com.senzhi.module.geo.pojo;

import java.util.Date;
import java.math.BigDecimal;

/**
 * geo 模块，作业分区持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class WorkareaPartition {
    private Long id;
    private Long workareaId;
    private Long parentPartitionId;
    private String partitionName;
    private String geometryJson;
    private BigDecimal areaSize;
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

    /** @return parent_partition_id 字段值 */
    public Long getParentPartitionId() {
        return parentPartitionId;
    }

    /** @param parentPartitionId parent_partition_id 字段值 */
    public void setParentPartitionId(Long parentPartitionId) {
        this.parentPartitionId = parentPartitionId;
    }

    /** @return partition_name 字段值 */
    public String getPartitionName() {
        return partitionName;
    }

    /** @param partitionName partition_name 字段值 */
    public void setPartitionName(String partitionName) {
        this.partitionName = partitionName;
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
