package com.sz.field.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 作业区，对应 work_area 表。
 * boundary_json 约定：矩形/多边形为闭合顶点 [{"lng":..,"lat":..},…]；
 * 圆形为 {"type":"circle","radius":米}。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class WorkArea implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long orgId;
    private String name;
    private String areaType;
    private BigDecimal centerLng;
    private BigDecimal centerLat;
    private String boundaryJson;
    private String description;
    private String status;
    private Long creatorId;
    private Integer deleted;
    private Date createTime;
    private Date updateTime;

    /** 分区数量（非表字段，列表展示用） */
    private Integer zoneCount;
    /** 任务数量（非表字段，列表展示用） */
    private Integer taskCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAreaType() {
        return areaType;
    }

    public void setAreaType(String areaType) {
        this.areaType = areaType;
    }

    public BigDecimal getCenterLng() {
        return centerLng;
    }

    public void setCenterLng(BigDecimal centerLng) {
        this.centerLng = centerLng;
    }

    public BigDecimal getCenterLat() {
        return centerLat;
    }

    public void setCenterLat(BigDecimal centerLat) {
        this.centerLat = centerLat;
    }

    public String getBoundaryJson() {
        return boundaryJson;
    }

    public void setBoundaryJson(String boundaryJson) {
        this.boundaryJson = boundaryJson;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(Long creatorId) {
        this.creatorId = creatorId;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getZoneCount() {
        return zoneCount;
    }

    public void setZoneCount(Integer zoneCount) {
        this.zoneCount = zoneCount;
    }

    public Integer getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
    }
}
