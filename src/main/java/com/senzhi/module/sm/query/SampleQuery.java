package com.senzhi.module.sm.query;

import com.senzhi.common.PageQuery;

/** 样本筛选及服务端数据范围。模块：sm，作者：M4，日期：2026-12-08。 */
public class SampleQuery extends PageQuery {
    private Long speciesId;
    private String mediaType;
    private Long orgId;
    private String keyword;
    private Long viewerId;
    private Long managedOrg;
    private boolean administrator;

    public Long getSpeciesId() { return speciesId; }
    public void setSpeciesId(Long value) { speciesId = value; }
    public String getMediaType() { return mediaType; }
    public void setMediaType(String value) { mediaType = value; }
    public Long getOrgId() { return orgId; }
    public void setOrgId(Long value) { orgId = value; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String value) { keyword = value; }
    public Long getViewerId() { return viewerId; }
    public Long getManagedOrg() { return managedOrg; }
    public boolean isAdministrator() { return administrator; }

    /** 使用已经鉴权的登录信息设置范围。 */
    public void restrictTo(Long userId, Long unit, boolean admin) {
        viewerId = userId;
        managedOrg = unit;
        administrator = admin;
    }
}
