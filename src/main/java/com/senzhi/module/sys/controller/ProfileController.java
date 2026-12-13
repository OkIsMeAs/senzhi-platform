package com.senzhi.module.sys.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.UserService;

/**
 * 个人中心：任何已登录用户维护自己的资料与口令。
 * 只改真实姓名、邮箱、手机号；角色、状态、单位由账号管理统一维护。
 * 模块：sys　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/sys/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @GetMapping("")
    public String pageView() {
        return "sys/profile";
    }

    @GetMapping("/data")
    @ResponseBody
    public Result<SysUser> data(HttpSession session) {
        return Result.ok(userService.detail(current(session).getId()));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@RequestParam("realName") String realName,
                             @RequestParam(value = "email", required = false) String email,
                             @RequestParam(value = "phone", required = false) String phone,
                             HttpSession session) {
        LoginUser loginUser = current(session);
        userService.updateProfile(loginUser.getId(), realName, email, phone);
        loginUser.setRealName(realName == null ? null : realName.trim());
        session.setAttribute(SessionKeys.LOGIN_USER, loginUser);
        return Result.ok("资料已保存", null);
    }

    private LoginUser current(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}