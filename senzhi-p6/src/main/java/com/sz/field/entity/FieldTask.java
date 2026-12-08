package com.sz.field.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 调查任务，对应 field_task 表。
 * 状态机：DRAFT→PUBLISHED→RUNNING→WAIT_CHECK→COMPLETED；DRAFT/PUBLISHED→CANCELLED。
 * 任务主状态只由 P6 改写，P7/P9 通过 FieldTaskService.updateStatus 回写。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class FieldTask implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long projectId;
    private Long areaId;
    private Long subareaId;
    private Long executorId;
    private String execMode;
    private Long targetSpeciesId;
    private String requirement;
    private Date startTime;
    private Date endTime;
    private String currentStatus;
    private String snapshotJson;
    private Integer deleted;
    private Date createTime;
    private Date updateTime;

    /** 非表字段：项目名 / 作业区名 / 分区名 / 执行人显示名（执行人名经 P2 服务查询） */
    private String projectName;
    private String areaName;
    private String subareaName;
    private String executorName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public Long getSubareaId() {
        return subareaId;
    }

    public void setSubareaId(Long subareaId) {
        this.subareaId = subareaId;
    }

    public Long getExecutorId() {
        return executorId;
    }

    public void setExecutorId(Long executorId) {
        this.executorId = executorId;
    }

    public String getExecMode() {
        return execMode;
    }

    public void setExecMode(String execMode) {
        this.execMode = execMode;
    }

    public Long getTargetSpeciesId() {
        return targetSpeciesId;
    }

    public void setTargetSpeciesId(Long targetSpeciesId) {
        this.targetSpeciesId = targetSpeciesId;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getSnapshotJson() {
        return snapshotJson;
    }

    public void setSnapshotJson(String snapshotJson) {
        this.snapshotJson = snapshotJson;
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

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public String getSubareaName() {
        return subareaName;
    }

    public void setSubareaName(String subareaName) {
        this.subareaName = subareaName;
    }

    public String getExecutorName() {
        return executorName;
    }

    public void setExecutorName(String executorName) {
        this.executorName = executorName;
    }
}
