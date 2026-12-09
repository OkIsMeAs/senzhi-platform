package com.senzhi.module.cm.controller;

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
import com.senzhi.module.cm.pojo.CmReport;
import com.senzhi.module.cm.query.ReportQuery;
import com.senzhi.module.cm.service.ReportService;


/**
 * 举报：提交、列表与处理。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Controller
@RequestMapping("/cm/report")
@com.senzhi.common.RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("")
    public String pageView() {
        return "cm/report";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<CmReport>> page(@ModelAttribute ReportQuery query) {
        return Result.ok(reportService.page(query));
    }

    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@ModelAttribute CmReport report, HttpSession session) {
        reportService.submit(report, currentUser(session).getId());
        return Result.ok("举报已提交", null);
    }

    @PostMapping("/audit")
    @ResponseBody
    public Result<Void> audit(@RequestParam("id") Long id, @RequestParam("status") String status,
                              @RequestParam(value = "opinion", required = false) String opinion,
                              HttpSession session) {
        reportService.auditHandle(id, status, opinion, currentUser(session).getId());
        return Result.ok("处理完成", null);
    }

    @GetMapping("/pendingCount")
    @ResponseBody
    public Result<Long> pendingCount() {
        return Result.ok(reportService.countPending());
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
