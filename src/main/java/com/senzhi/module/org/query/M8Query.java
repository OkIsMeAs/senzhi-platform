package com.senzhi.module.org.query;

import java.time.LocalDate;
import java.sql.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.senzhi.common.PageQuery;

/**
 * org / geo 模块，后台列表筛选条件。单位授权范围由服务端另行计算。
 * @author M8
 * @since 2026-12-08
 */
public class M8Query extends PageQuery {
    private static final long serialVersionUID = 1L;

    private String keyword;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate createdOn;
    private String status;
    private String type;
    private Long orgId;
    private Long workareaId;
    private Long projectId;
    private Long partitionId;
    private Long userId;

    /** @return 创建日期筛选项 */
    public LocalDate getCreatedOn() {
        return createdOn;
    }

    /** @param createdOn 创建日期 */
    public void setCreatedOn(LocalDate createdOn) {
        this.createdOn = createdOn;
    }

    /** @return 创建日期开始日 */
    public Date getCreatedStart() {
        return createdOn == null ? null : Date.valueOf(createdOn);
    }

    /** @return 创建日期次日，用作不含上界 */
    public Date getCreatedEnd() {
        return createdOn == null ? null : Date.valueOf(createdOn.plusDays(1));
    }

    /** @return keyword 筛选条件 */
    public String getKeyword() {
        return keyword;
    }

    /** @param keyword 筛选值 */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /** @return status 筛选条件 */
    public String getStatus() {
        return status;
    }

    /** @param status 筛选值 */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return type 筛选条件 */
    public String getType() {
        return type;
    }

    /** @param type 筛选值 */
    public void setType(String type) {
        this.type = type;
    }

    /** @return orgId 筛选条件 */
    public Long getOrgId() {
        return orgId;
    }

    /** @param orgId 筛选值 */
    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    /** @return workareaId 筛选条件 */
    public Long getWorkareaId() {
        return workareaId;
    }

    /** @param workareaId 筛选值 */
    public void setWorkareaId(Long workareaId) {
        this.workareaId = workareaId;
    }

    /** @return projectId 筛选条件 */
    public Long getProjectId() {
        return projectId;
    }

    /** @param projectId 筛选值 */
    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    /** @return partitionId 筛选条件 */
    public Long getPartitionId() {
        return partitionId;
    }

    /** @param partitionId 筛选值 */
    public void setPartitionId(Long partitionId) {
        this.partitionId = partitionId;
    }

    /** @return userId 筛选条件 */
    public Long getUserId() {
        return userId;
    }

    /** @param userId 筛选值 */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** @return 成员列表按数字账号主键查询，非数字关键词不匹配 */
    public Long getKeywordUserId() {
        if (keyword == null || !keyword.matches("[0-9]{1,18}")) {
            return -1L;
        }
        return Long.parseLong(keyword);
    }
}
