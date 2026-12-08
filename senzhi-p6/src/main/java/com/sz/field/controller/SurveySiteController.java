package com.sz.field.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.common.Result;
import com.sz.common.SessionKeys;
import com.sz.field.dto.SiteBatchSave;
import com.sz.field.entity.SurveySite;
import com.sz.field.service.SurveySiteService;

/**
 * 样线样点：点位编辑页数据源、批量保存（仅草稿任务）、单条删除。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/site")
public class SurveySiteController {

    @Autowired
    private SurveySiteService surveySiteService;

    @GetMapping("")
    public String pageView() {
        return "field/site";
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<SurveySite>> list(@RequestParam("taskId") Long taskId, HttpSession session) {
        return Result.ok(surveySiteService.list(taskId, requireLogin(session)));
    }

    @PostMapping("/saveBatch")
    @ResponseBody
    public Result<Void> saveBatch(@RequestBody SiteBatchSave batch, HttpSession session) {
        surveySiteService.saveBatch(batch, requireLogin(session));
        return Result.ok("点位已保存", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        surveySiteService.remove(id, requireLogin(session));
        return Result.ok("删除成功", null);
    }

    private LoginUser requireLogin(HttpSession session) {
        LoginUser loginUser = session == null
                ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
