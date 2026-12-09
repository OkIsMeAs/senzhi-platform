package com.senzhi.module.org.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.org.service.AccountDirectory;
import com.senzhi.module.org.vo.AccountOption;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.query.UserQuery;
import com.senzhi.module.sys.service.UserService;

/**
 * org 模块，使用 M1 账号 Service 查询已有账号。
 * @author M8
 * @since 2026-12-08
 */
@Service("orgAccountDirectory")
public class SysAccountDirectory implements AccountDirectory {
    @Autowired
    private UserService userService;

    /** {@inheritDoc} */
    @Override
    public AccountOption findEnabled(Long userId) {
        try {
            SysUser user = userService.detail(userId);
            return "ENABLED".equals(user.getStatus()) ? option(user) : null;
        } catch (BusinessException exception) {
            if (exception.getCode() == ErrorCode.NOT_FOUND) {
                return null;
            }
            throw exception;
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<AccountOption> listEnabled(String keyword, int limit) {
        UserQuery query = new UserQuery();
        query.setKeyword(keyword);
        query.setStatus("ENABLED");
        query.setPageSize(limit);
        return userService.page(query).getList().stream().map(this::option).collect(Collectors.toList());
    }

    private AccountOption option(SysUser user) {
        return new AccountOption(user.getId(), user.getUsername(), user.getRealName());
    }
}
