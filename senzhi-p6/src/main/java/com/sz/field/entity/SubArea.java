package com.sz.field.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 作业分区，对应 sub_area 表。分区边界必须完全位于父作业区内（服务端校验）。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class SubArea implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long areaId;
    private String name;
    private String boundaryJson;
    private Long leaderId;
    private String status;
    private Date createTime;
    private Date updateTime;

    /** 父作业区名称（非表字段，列表展示用） */
    private String areaName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBoundaryJson() {
        return boundaryJson;
    }

    public void setBoundaryJson(String boundaryJson) {
        this.boundaryJson = boundaryJson;
    }

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }
}
