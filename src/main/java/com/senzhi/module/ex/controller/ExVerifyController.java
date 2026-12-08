package com.senzhi.module.ex.controller;

import java.util.List;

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
import com.senzhi.module.ex.pojo.VerVerification;
import com.senzhi.module.ex.query.VerVerificationQuery;
import com.senzhi.module.ex.service.ExVerifyService;

/** 复核控制器：专家提交「确认 / 更正 / 存疑」，以及查询复核流水。 模块：ex　作者：M7　日期：2026-12-08 */
@Controller
@RequestMapping("/ex/verify")
public class ExVerifyController {

    @Autowired
    private ExVerifyService verifyService;

    /** 复核页：上半部分提交复核，下半部分看历史。 */
    @GetMapping("")
    public String pageView() {
        return "ex/verify/list";
    }

    /** 提交复核。 */
    @PostMapping("/save")
    @ResponseBody
    @RequireRole({"ROLE_EXPERT"})
    public Result<Long> save(@ModelAttribute VerVerification verification, HttpSession session) {
        Long id = verifyService.saveVerification(verification, currentUser(session));
        return Result.ok("复核结论已记录", id);
    }

    /** 分页查询复核记录：管理员全量，专家只看自己做的。 */
    @GetMapping("/page")
    @ResponseBody
    @RequireRole({"ROLE_EXPERT", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<PageResult<VerVerification>> page(@ModelAttribute VerVerificationQuery query,
                                                    HttpSession session) {
        return Result.ok(verifyService.pageVerifications(query, currentUser(session)));
    }

    /** 某个对象的复核历史，时间倒序，第一行就是最新结论。 */
    @GetMapping("/history")
    @ResponseBody
    @RequireRole({"ROLE_EXPERT", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<List<VerVerification>> history(@RequestParam("targetType") String targetType,
                                                 @RequestParam("targetId") Long targetId,
                                                 HttpSession session) {
        return Result.ok(verifyService.listByTarget(targetType, targetId, currentUser(session)));
    }

    /** 会话取当前登录人。 */
    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = session == null ? null
                : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
