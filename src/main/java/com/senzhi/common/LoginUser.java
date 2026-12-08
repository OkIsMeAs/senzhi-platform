package com.senzhi.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录态对象，存于会话 LOGIN_USER；permSet 同步存入 LOGIN_PERM_SET。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String realName;
    private Long orgId;
    private List<String> roleCodes = new ArrayList<String>();
    private Set<String> permSet = new HashSet<String>();
    private String activeRole;
    private String expertField;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public List<String> getRoleCodes() {
        return roleCodes;
    }

    public void setRoleCodes(List<String> roleCodes) {
        this.roleCodes = roleCodes;
    }

    public Set<String> getPermSet() {
        return permSet;
    }

    public void setPermSet(Set<String> permSet) {
        this.permSet = permSet;
    }

    public String getActiveRole() {
        return activeRole;
    }

    public void setActiveRole(String activeRole) {
        this.activeRole = activeRole;
    }

    public String getExpertField() {
        return expertField;
    }

    public void setExpertField(String expertField) {
        this.expertField = expertField;
    }

    /** 显示名：优先真实姓名。 */
    public String getDisplayName() {
        return realName == null || realName.length() == 0 ? username : realName;
    }
}
