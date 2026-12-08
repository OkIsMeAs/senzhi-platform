package com.senzhi.module.org.vo;

/**
 * org 模块，供添加成员使用的账号候选项。
 * @author M8
 * @since 2026-12-08
 */
public final class AccountOption {
    private final Long userId;
    private final String username;
    private final String realName;

    /**
     * 创建只含选人所需字段的数据。
     * @param userId 账号主键
     * @param username 登录名
     * @param realName 姓名
     */
    public AccountOption(Long userId, String username, String realName) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
    }

    /** @return 账号主键 */
    public Long getUserId() {
        return userId;
    }

    /** @return 登录名 */
    public String getUsername() {
        return username;
    }

    /** @return 姓名 */
    public String getRealName() {
        return realName;
    }
}
