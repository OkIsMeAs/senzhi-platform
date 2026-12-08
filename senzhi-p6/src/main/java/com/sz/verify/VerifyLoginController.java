package com.sz.verify;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sz.common.LoginUser;
import com.sz.common.SessionKeys;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * ★ 验证专用：登录桩（演示账号直接进，模拟 P1 登录）。
 * 不随模块合并。
 */
@Controller
@RequestMapping("/login")
public class VerifyLoginController {

    @GetMapping("")
    public String pageView() {
        return "login";
    }

    @PostMapping("")
    public String doLogin(@RequestParam("userId") Long userId, HttpServletRequest request) {
        LoginUser user = build(userId);
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionKeys.LOGIN_USER, user);
        return "redirect:/field/area";
    }

    private LoginUser build(Long userId) {
        LoginUser user = new LoginUser();
        user.setId(userId);
        if (userId.longValue() == 1L) {
            user.setRealName("系统管理员");
            user.getRoleCodes().add("ROLE_ADMIN");
            user.getRoleCodes().add("ROLE_SUPER_ADMIN");
        } else if (userId.longValue() == 4L) {
            user.setRealName("野外队员");
            user.setOrgId(1L);
            user.getRoleCodes().add("ROLE_USER");
            user.getRoleCodes().add("ROLE_WORKER");
        } else {
            user.setRealName("普通用户");
            user.setOrgId(2L);
            user.getRoleCodes().add("ROLE_USER");
        }
        return user;
    }
}
