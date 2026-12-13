package com.senzhi.module.mobile.controller;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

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
import com.senzhi.common.MobileAuthInterceptor;
import com.senzhi.common.Result;
import com.senzhi.module.mobile.support.MobileTokenStore;
import com.senzhi.module.sys.service.AuthService;

/**
 * 移动端认证接口：登录签发令牌、查询当前身份、退出。
 * 与 PC 端共用 AuthService，账号口令校验逻辑只有一份。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/api/auth")
public class MobileAuthApiController {

    @Autowired
    private AuthService authService;

    /** 参数：username、password（表单或 urlencoded）。返回 token 与登录身份。 */
    @PostMapping("/login")
    @ResponseBody
    public Result<Map<String, Object>> login(@RequestParam("username") String username,
                                             @RequestParam("password") String password,
                                             HttpServletRequest request) {
        LoginUser loginUser = authService.login(username, password, IpUtil.getIp(request));
        // 权限集合不下发到客户端，只保留身份与角色码
        loginUser.setPermSet(null);
        String token = MobileTokenStore.create(loginUser);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put("token", token);
        data.put("user", loginUser);
        data.put("roles", loginUser.getRoleCodes());
        return Result.ok("登录成功", data);
    }

    @GetMapping("/me")
    @ResponseBody
    public Result<LoginUser> me(HttpServletRequest request) {
        return Result.ok(current(request));
    }

    @PostMapping("/logout")
    @ResponseBody
    public Result<Void> logout(HttpServletRequest request) {
        MobileTokenStore.remove(resolveToken(request));
        return Result.ok("已退出登录", null);
    }

    private LoginUser current(HttpServletRequest request) {
        LoginUser loginUser = (LoginUser) request.getAttribute(MobileAuthInterceptor.LOGIN_USER_ATTR);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }

    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader("X-Token");
        return token == null || token.trim().length() == 0 ? request.getParameter("token") : token;
    }
}