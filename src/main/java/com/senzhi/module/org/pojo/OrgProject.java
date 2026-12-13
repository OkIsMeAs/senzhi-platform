package com.senzhi.module.org.pojo;

import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * org 模块，调查项目持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class OrgProject {
    private Long id;
    private String projectNo;
    private String projectName;
    private Long orgId;
    private Long leaderId;
    private Date startDate;
    private Date endDate;
    private String status;
    private String intro;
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

    /** @return project_no 字段值 */
    public String getProjectNo() {
        return projectNo;
    }

    /** @param projectNo project_no 字段值 */
    public void setProjectNo(String projectNo) {
        this.projectNo = projectNo;
    }

    /** @return project_name 字段值 */
    public String getProjectName() {
        return projectName;
    }

    /** @param projectName project_name 字段值 */
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    /** @return org_id 字段值 */
    public Long getOrgId() {
        return orgId;
    }

    /** @param orgId org_id 字段值 */
    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    /** @return leader_id 字段值 */
    public Long getLeaderId() {
        return leaderId;
    }

    /** @param leaderId leader_id 字段值 */
    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    /** @return start_date 字段值 */
    public Date getStartDate() {
        return startDate;
    }

    /** @param startDate start_date 字段值 */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    /** @return end_date 字段值 */
    public Date getEndDate() {
        return endDate;
    }

    /** @param endDate end_date 字段值 */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    /** @return status 字段值 */
    public String getStatus() {
        return status;
    }

    /** @param status status 字段值 */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return intro 字段值 */
    public String getIntro() {
        return intro;
    }

    /** @param intro intro 字段值 */
    public void setIntro(String intro) {
        this.intro = intro;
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
