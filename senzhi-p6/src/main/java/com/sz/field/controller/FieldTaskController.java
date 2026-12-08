package com.sz.field.controller;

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
import com.sz.common.PageResult;
import com.sz.common.Result;
import com.sz.common.SessionKeys;
import com.sz.field.dto.TaskQuery;
import com.sz.field.entity.FieldTask;
import com.sz.field.service.FieldTaskService;

/**
 * 调查任务：任务设计、发布（锁快照）、开始、取消、删除；
 * updateStatus 为 P7/P9 回写统一入口（任务主状态只由 P6 改写）。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/task")
public class FieldTaskController {

    @Autowired
    private FieldTaskService fieldTaskService;

    @GetMapping("")
    public String pageView() {
        return "field/task";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<FieldTask>> page(@ModelAttribute TaskQuery query, HttpSession session) {
        return Result.ok(fieldTaskService.page(query, current(session)));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<FieldTask> detail(@RequestParam("id") Long id, HttpSession session) {
        return Result.ok(fieldTaskService.detail(id, requireLogin(session)));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute FieldTask task, HttpSession session) {
        fieldTaskService.save(task, requireLogin(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/publish")
    @ResponseBody
    public Result<Void> publish(@RequestParam("id") Long id, HttpSession session) {
        fieldTaskService.publish(id, requireLogin(session));
        return Result.ok("任务已发布，计划快照已锁定", null);
    }

    @PostMapping("/start")
    @ResponseBody
    public Result<Void> start(@RequestParam("id") Long id, HttpSession session) {
        fieldTaskService.start(id, requireLogin(session));
        return Result.ok("任务已开始", null);
    }

    @PostMapping("/cancel")
    @ResponseBody
    public Result<Void> cancel(@RequestParam("id") Long id, HttpSession session) {
        fieldTaskService.cancel(id, requireLogin(session));
        return Result.ok("任务已取消", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        fieldTaskService.remove(id, requireLogin(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<com.sz.field.dto.BatchResult> batchRemove(@RequestParam("ids") Long[] ids,
                                                            HttpSession session) {
        return Result.ok(fieldTaskService.batchRemove(java.util.Arrays.asList(ids), requireLogin(session)));
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        fieldTaskService.updateStatus(id, status, requireLogin(session));
        return Result.ok("状态已更新", null);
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
