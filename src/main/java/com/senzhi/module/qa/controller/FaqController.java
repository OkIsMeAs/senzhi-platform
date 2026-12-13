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
import com.senzhi.module.qa.pojo.QaFaq;
import com.senzhi.module.qa.query.FaqQuery;
import com.senzhi.module.qa.service.FaqService;


/**
 * 问答样例管理：分页、保存、启停与删除。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Controller
@RequestMapping("/qa/faq")
@com.senzhi.common.RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class FaqController {

    @Autowired
    private FaqService faqService;

    @GetMapping("")
    public String pageView() {
        return "qa/faq";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<QaFaq>> page(@ModelAttribute FaqQuery query) {
        return Result.ok(faqService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<QaFaq> detail(@RequestParam("id") Long id) {
        return Result.ok(faqService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute QaFaq faq, HttpSession session) {
        faqService.save(faq, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        faqService.remove(id, currentId(session));
        return Result.ok("已删除", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id, @RequestParam("status") String status,
                                     HttpSession session) {
        faqService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
    }

    private Long currentId(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        return user == null ? null : user.getId();
    }
}
