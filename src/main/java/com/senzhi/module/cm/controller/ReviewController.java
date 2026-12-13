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
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;
import com.senzhi.module.cm.service.ReviewService;


/**
 * 审核：待审帖子列表与审核通过/退回/下架。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Controller
@RequestMapping("/cm/review")
@com.senzhi.common.RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("")
    public String pageView() {
        return "cm/review";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<CmPost>> page(@ModelAttribute PostQuery query) {
        return Result.ok(reviewService.pendingPage(query));
    }

    @PostMapping("/audit")
    @ResponseBody
    public Result<Void> audit(@RequestParam("id") Long id, @RequestParam("result") String result,
                              @RequestParam(value = "opinion", required = false) String opinion,
                              HttpSession session) {
        reviewService.audit(id, result, opinion, currentUser(session).getId());
        return Result.ok("审核完成", null);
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
