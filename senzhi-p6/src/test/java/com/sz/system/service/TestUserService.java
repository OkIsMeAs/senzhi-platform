package com.sz.system.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * ★ 本地验证用 UserService 实现（仅测试，不随模块合并）；
 * 合并进 P1/P2 骨架后由 P2 的真实实现替代。
 */
@Service("userService")
public class TestUserService implements UserService {

    @Autowired
    private JdbcTemplate jdbc;

    @Override
    public String displayName(Long userId) {
        List<String> names = jdbc.queryForList(
                "SELECT name FROM `user` WHERE id = ?", String.class, userId);
        return names.isEmpty() ? "" : names.get(0);
    }

    @Override
    public boolean isMemberOfOrg(Long orgId, Long userId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(1) FROM `user` WHERE id = ? AND org_id = ?",
                Integer.class, userId, orgId);
        return count != null && count.intValue() > 0;
    }

    @Override
    public List<Long> listMemberIds(Long orgId) {
        return jdbc.queryForList(
                "SELECT id FROM `user` WHERE org_id = ?", Long.class, orgId);
    }
}
