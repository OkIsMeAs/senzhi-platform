package com.senzhi.module.org.service;

import java.util.List;
import com.senzhi.module.org.vo.AccountOption;

/**
 * org 模块，与 M1 账号 Service 对接的只读端口。
 * @author M8
 * @since 2026-12-08
 */
public interface AccountDirectory {
    /**
     * 查找一个已存在且启用的账号。
     * @param userId 账号主键
     * @return 可选择账号，不存在或已禁用时为空
     */
    AccountOption findEnabled(Long userId);

    /**
     * 按账号、工号或姓名查找已启用账号。
     * @param keyword 检索词
     * @param limit 结果条数上限
     * @return 不含凭证的候选项
     */
    List<AccountOption> listEnabled(String keyword, int limit);
}
