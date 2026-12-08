package com.sz.field.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 样线样点，对应 survey_site 表。
 * type：LINE 样线、POINT 样点；parent_id 0 为一级样线，样点指向所属样线。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class SurveySite implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long areaId;
    private Long taskId;
    private Long parentId;
    private String name;
    private String type;
    private BigDecimal lng;
    private BigDecimal lat;
    private Integer radius;
    private Integer photoRequired;
    private String note;
    private String publicGranularity;
    private Date createTime;
    private Date updateTime;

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

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getLng() {
        return lng;
    }

    public void setLng(BigDecimal lng) {
        this.lng = lng;
    }

    public BigDecimal getLat() {
        return lat;
    }

    public void setLat(BigDecimal lat) {
        this.lat = lat;
    }

    public Integer getRadius() {
        return radius;
    }

    public void setRadius(Integer radius) {
        this.radius = radius;
    }

    public Integer getPhotoRequired() {
        return photoRequired;
    }

    public void setPhotoRequired(Integer photoRequired) {
        this.photoRequired = photoRequired;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPublicGranularity() {
        return publicGranularity;
    }

    public void setPublicGranularity(String publicGranularity) {
        this.publicGranularity = publicGranularity;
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
}
