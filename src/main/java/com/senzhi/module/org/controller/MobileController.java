package com.senzhi.module.org.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.org.service.M8Actor;

/**
 * 移动端入口：单位与项目、作业区与地图。页面数据由 M8 统一接口提供。
 * @author M8
 * @since 2026-12-09
 */
@Controller
public class MobileController {

    /**
     * 移动端单位与项目入口。
     * @param session 当前会话
     * @param model 页面模型
     * @return 逻辑视图名
     */
    @GetMapping("/mobile/org")
    public String organization(HttpSession session, Model model) {
        M8Actor actor = actor(session);
        model.addAttribute("m8Write", actor.canWrite());
        model.addAttribute("m8System", actor.isSystemManager());
        model.addAttribute("m8Create", actor.isGlobal());
        return "mobile/org/index";
    }

    /**
     * 移动端作业区与地图入口。
     * @param session 当前会话
     * @param model 页面模型
     * @return 逻辑视图名
     */
    @GetMapping("/mobile/geo")
    public String geography(HttpSession session, Model model) {
        M8Actor actor = actor(session);
        model.addAttribute("m8Write", actor.canWrite());
        model.addAttribute("m8System", actor.isSystemManager());
        model.addAttribute("m8Create", actor.canWrite());
        return "mobile/geo/index";
    }

    private M8Actor actor(HttpSession session) {
        Object user = session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "请先登录后再使用移动端");
        }
        return M8Actor.from(session);
    }
}
