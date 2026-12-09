package com.senzhi.module.org.pojo;

import java.util.Date;

/**
 * org 模块，单位成员持久化对象。
 * @author M8
 * @since 2026-12-08
 */
public class OrgMember {
    private Long id;
    private Long orgId;
    private Long userId;
    private String memberRole;
    private Date joinTime;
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

    /** @return org_id 字段值 */
    public Long getOrgId() {
        return orgId;
    }

    /** @param orgId org_id 字段值 */
    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    /** @return user_id 字段值 */
    public Long getUserId() {
        return userId;
    }

    /** @param userId user_id 字段值 */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** @return member_role 字段值 */
    public String getMemberRole() {
        return memberRole;
    }

    /** @param memberRole member_role 字段值 */
    public void setMemberRole(String memberRole) {
        this.memberRole = memberRole;
    }

    /** @return join_time 字段值 */
    public Date getJoinTime() {
        return joinTime;
    }

    /** @param joinTime join_time 字段值 */
    public void setJoinTime(Date joinTime) {
        this.joinTime = joinTime;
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
