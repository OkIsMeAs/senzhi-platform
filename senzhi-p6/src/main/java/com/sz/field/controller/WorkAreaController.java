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
import com.sz.field.dto.AreaQuery;
import com.sz.field.dto.BatchResult;
import com.sz.field.entity.WorkArea;
import com.sz.field.service.WorkAreaService;

/**
 * 作业区：列表页、分页、详情、保存（绘制）、删除、批量删除、启停、下拉数据源。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/area")
public class WorkAreaController {

    @Autowired
    private WorkAreaService workAreaService;

    @GetMapping("")
    public String pageView() {
        return "field/area";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<WorkArea>> page(@ModelAttribute AreaQuery query, HttpSession session) {
        return Result.ok(workAreaService.page(query, current(session)));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<WorkArea> detail(@RequestParam("id") Long id, HttpSession session) {
        return Result.ok(workAreaService.detail(id, requireLogin(session)));
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<java.util.List<WorkArea>> list(HttpSession session) {
        return Result.ok(workAreaService.listAll(current(session)));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute WorkArea area, HttpSession session) {
        workAreaService.save(area, requireLogin(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        workAreaService.remove(id, requireLogin(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<BatchResult> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok(workAreaService.batchRemove(java.util.Arrays.asList(ids), requireLogin(session)));
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        workAreaService.updateStatus(id, status, requireLogin(session));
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
