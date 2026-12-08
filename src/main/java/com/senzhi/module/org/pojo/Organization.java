package com.senzhi.module.org.pojo;

import java.util.Date;

/**
 * org 模块，单位持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class Organization {
    private Long id;
    private String orgNo;
    private String orgName;
    private String orgType;
    private Long parentId;
    private String contactName;
    private String contactPhone;
    private String address;
    private String status;
    private Integer sortNo;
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

    /** @return org_no 字段值 */
    public String getOrgNo() {
        return orgNo;
    }

    /** @param orgNo org_no 字段值 */
    public void setOrgNo(String orgNo) {
        this.orgNo = orgNo;
    }

    /** @return org_name 字段值 */
    public String getOrgName() {
        return orgName;
    }

    /** @param orgName org_name 字段值 */
    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    /** @return org_type 字段值 */
    public String getOrgType() {
        return orgType;
    }

    /** @param orgType org_type 字段值 */
    public void setOrgType(String orgType) {
        this.orgType = orgType;
    }

    /** @return parent_id 字段值 */
    public Long getParentId() {
        return parentId;
    }

    /** @param parentId parent_id 字段值 */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /** @return contact_name 字段值 */
    public String getContactName() {
        return contactName;
    }

    /** @param contactName contact_name 字段值 */
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    /** @return contact_phone 字段值 */
    public String getContactPhone() {
        return contactPhone;
    }

    /** @param contactPhone contact_phone 字段值 */
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    /** @return address 字段值 */
    public String getAddress() {
        return address;
    }

    /** @param address address 字段值 */
    public void setAddress(String address) {
        this.address = address;
    }

    /** @return status 字段值 */
    public String getStatus() {
        return status;
    }

    /** @param status status 字段值 */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return sort_no 字段值 */
    public Integer getSortNo() {
        return sortNo;
    }

    /** @param sortNo sort_no 字段值 */
    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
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
