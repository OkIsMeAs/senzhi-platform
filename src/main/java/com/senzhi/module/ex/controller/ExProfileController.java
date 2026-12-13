package com.senzhi.module.ex.controller;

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
import com.senzhi.module.ex.pojo.ExProfile;
import com.senzhi.module.ex.query.ExProfileQuery;
import com.senzhi.module.ex.service.ExProfileService;

/** 专家资料控制器：申请页 + 管理员审核接口。 模块：ex　作者：M7　日期：2026-12-08 */
@Controller
@RequestMapping("/ex/profile")
public class ExProfileController {

    @Autowired
    private ExProfileService profileService;

    /** 专家申请页，同时也是管理员的审核列表页（页面内按角色显示不同区块）。 */
    @GetMapping("")
    public String pageView() {
        return "ex/profile/list";
    }

    /** 我的专家资料。没有则返回 data=null，页面判空后渲染空表单。 */
    @GetMapping("/mine")
    @ResponseBody
    public Result<ExProfile> mine(HttpSession session) {
        return Result.ok(profileService.myProfile(currentUser(session).getId()));
    }

    /** 管理员：分页查看全部申请。 */
    @GetMapping("/page")
    @ResponseBody
    @RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<PageResult<ExProfile>> page(@ModelAttribute ExProfileQuery query,
                                              HttpSession session) {
        return Result.ok(profileService.pageProfiles(query, currentUser(session)));
    }

    /** 提交或重新提交申请。 */
    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute ExProfile profile, HttpSession session) {
        profileService.saveProfile(profile, currentUser(session));
        return Result.ok("申请已提交，请等待管理员审核", null);
    }

    /** 管理员审核。 */
    @PostMapping("/audit")
    @ResponseBody
    @RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> audit(@RequestParam("id") Long id,
                              @RequestParam("status") String status,
                              @RequestParam(value = "opinion", required = false) String opinion,
                              HttpSession session) {
        profileService.auditProfile(id, status, opinion, currentUser(session));
        return Result.ok("APPROVED".equals(status) ? "已通过，已授予专家角色" : "已驳回", null);
    }

    /** 会话取当前登录人，与 ExQuestionController 同一写法。 */
    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = session == null ? null
                : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
