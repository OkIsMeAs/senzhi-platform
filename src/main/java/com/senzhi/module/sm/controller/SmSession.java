package com.senzhi.module.sm.controller;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.SessionKeys;

import javax.servlet.http.HttpSession;

/** 读取平台登录会话并校验异步提交。模块：sm，作者：M4，日期：2026-12-08。 */
final class SmSession {
    private SmSession() {
    }

    static LoginUser user(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "请登录后使用");
        }
        return user;
    }

    static void checkAjax(String header) {
        if (!"XMLHttpRequest".equals(header)) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "请从样本中心提交操作");
        }
    }
}
