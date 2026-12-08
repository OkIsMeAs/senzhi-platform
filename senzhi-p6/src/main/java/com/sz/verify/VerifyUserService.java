package com.sz.verify;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.sz.system.service.UserService;

/**
 * ★ 验证专用：UserService 桩实现（查验证库 user 桩表，模拟 P2 服务）。不随模块合并。
 */
@Service("userService")
public class VerifyUserService implements UserService {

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
        return jdbc.queryForList("SELECT id FROM `user` WHERE org_id = ?", Long.class, orgId);
    }
}
