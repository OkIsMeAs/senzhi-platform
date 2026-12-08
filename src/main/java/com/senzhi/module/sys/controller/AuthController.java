package com.senzhi.module.sys.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.ErrorCode;
import com.senzhi.common.BusinessException;
import com.senzhi.common.IpUtil;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.AuthService;

/**
 * 认证入口：登录、注册、退出、找回与修改口令。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "sys/login";
    }

    @PostMapping("/login")
    @ResponseBody
    public Result<LoginUser> login(@RequestParam("username") String username,
                                   @RequestParam("password") String password,
                                   HttpServletRequest request, HttpSession session) {
        LoginUser loginUser = authService.login(username, password, IpUtil.getIp(request));
        session.setAttribute(SessionKeys.LOGIN_USER, loginUser);
        session.setAttribute(SessionKeys.LOGIN_ROLE_LIST, loginUser.getRoleCodes());
        session.setAttribute(SessionKeys.LOGIN_ACTIVE_ROLE, loginUser.getActiveRole());
        session.setAttribute(SessionKeys.LOGIN_PERM_SET, loginUser.getPermSet());
        return Result.ok("登录成功", loginUser);
    }

    @PostMapping("/logout")
    @ResponseBody
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }

    @GetMapping("/register")
    public String registerPage() {
        return "sys/register";
    }

    @PostMapping("/register")
    @ResponseBody
    public Result<Void> register(SysUser user,
                                 @RequestParam("rawPassword") String rawPassword,
                                 @RequestParam(value = "secretQuestion", required = false) String secretQuestion,
                                 @RequestParam(value = "secretAnswer", required = false) String secretAnswer) {
        user.setSecretQuestion(secretQuestion);
        user.setSecretAnswer(secretAnswer);
        authService.register(user, rawPassword);
        return Result.ok("注册成功，请登录", null);
    }

    @GetMapping("/secretQuestion")
    @ResponseBody
    public Result<String> secretQuestion(@RequestParam("username") String username) {
        return Result.ok(authService.secretQuestion(username));
    }

    @PostMapping("/resetPassword")
    @ResponseBody
    public Result<Void> resetPassword(@RequestParam("username") String username,
                                      @RequestParam("secretAnswer") String secretAnswer,
                                      @RequestParam("newPassword") String newPassword) {
        authService.resetPassword(username, secretAnswer, newPassword);
        return Result.ok("密码已重置，请重新登录", null);
    }

    @PostMapping("/changePassword")
    @ResponseBody
    public Result<Void> changePassword(@RequestParam("oldPassword") String oldPassword,
                                       @RequestParam("newPassword") String newPassword,
                                       HttpSession session) {
        LoginUser loginUser = current(session);
        authService.changePassword(loginUser.getId(), oldPassword, newPassword);
        return Result.ok("密码修改成功", null);
    }

    @GetMapping("/me")
    @ResponseBody
    public Result<LoginUser> me(HttpSession session) {
        LoginUser loginUser = current(session);
        loginUser.setPermSet(null);
        return Result.ok(loginUser);
    }

    private LoginUser current(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
