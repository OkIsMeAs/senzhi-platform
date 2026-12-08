package com.senzhi.module.sys.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.query.NoticeQuery;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 公告管理：分页、详情、保存、删除、发布与下线。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/notice")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("")
    public String pageView() {
        return "sys/notice";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<SysNotice>> page(@ModelAttribute NoticeQuery query) {
        return Result.ok(noticeService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<SysNotice> detail(@RequestParam("id") Long id) {
        return Result.ok(noticeService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute SysNotice notice, HttpSession session) {
        noticeService.save(notice, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        noticeService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        noticeService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
