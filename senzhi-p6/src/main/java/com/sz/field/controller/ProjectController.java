package com.sz.field.controller;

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

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.common.Result;
import com.sz.common.SessionKeys;
import com.sz.field.entity.Project;
import com.sz.field.service.ProjectService;

/**
 * 调查项目：列表（任务表单数据源）、保存、删除。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<Project>> list(HttpSession session) {
        return Result.ok(projectService.list(current(session)));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute Project project, HttpSession session) {
        projectService.save(project, requireLogin(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        projectService.remove(id, requireLogin(session));
        return Result.ok("删除成功", null);
    }

    private LoginUser current(HttpSession session) {
        return session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
    }

    private LoginUser requireLogin(HttpSession session) {
        LoginUser loginUser = current(session);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
