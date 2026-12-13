package com.senzhi.module.qa.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.qa.pojo.QaMessage;
import com.senzhi.module.qa.pojo.QaSession;
import com.senzhi.module.qa.query.SessionQuery;
import com.senzhi.module.qa.service.QaService;
import java.util.List;


/**
 * 问答会话：页面、会话列表、发问、消息历史。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Controller
@RequestMapping("/qa/session")
public class QaController {

    @Autowired
    private QaService qaService;

    @GetMapping("")
    public String pageView() {
        return "qa/chat";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<QaSession>> page(@ModelAttribute SessionQuery query, HttpSession session) {
        LoginUser user = currentUser(session);
        if (!isAdmin(user)) {
            query.setUserId(user.getId());
        }
        return Result.ok(qaService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<QaSession> detail(@RequestParam("id") Long id) {
        return Result.ok(qaService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Long> create(HttpSession session) {
        return Result.ok("会话已创建", qaService.saveSession(currentUser(session).getId()));
    }

    @GetMapping("/messages")
    @ResponseBody
    public Result<List<QaMessage>> messages(@RequestParam("id") Long id) {
        qaService.detail(id);
        return Result.ok(qaService.messages(id));
    }

    @PostMapping("/submit")
    @ResponseBody
    public Result<QaMessage> submit(@RequestParam("id") Long id, @RequestParam("content") String content,
                                    HttpSession session) {
        return Result.ok("已提问", qaService.submitAsk(id, content, currentUser(session).getId()));
    }

    @PostMapping("/close")
    @ResponseBody
    public Result<Void> close(@RequestParam("id") Long id, HttpSession session) {
        qaService.close(id, currentUser(session).getId());
        return Result.ok("会话已结束", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        qaService.remove(id, currentUser(session).getId());
        return Result.ok("已删除", null);
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new com.senzhi.common.BusinessException(com.senzhi.common.ErrorCode.NOT_LOGIN, "请先登录");
        }
        return user;
    }

    private boolean isAdmin(LoginUser user) {
        return user.getRoleCodes().contains("ROLE_ADMIN") || user.getRoleCodes().contains("ROLE_SUPER_ADMIN");
    }
}
