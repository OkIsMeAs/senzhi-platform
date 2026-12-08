package com.sz.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * ★ P1 公共层占位桩：会话登录用户。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String realName;
    private Long orgId;
    private List<String> roleCodes = new ArrayList<String>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
