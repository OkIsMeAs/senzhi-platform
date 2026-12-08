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
import com.sz.field.entity.SubArea;
import com.sz.field.service.SubAreaService;

/**
 * 作业分区：列表、保存（含父区包含校验）、删除、启停。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Controller
@RequestMapping("/field/zone")
public class SubAreaController {

    @Autowired
    private SubAreaService subAreaService;

    @GetMapping("")
    public String pageView() {
        return "field/zone";
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<SubArea>> list(@RequestParam("areaId") Long areaId, HttpSession session) {
        return Result.ok(subAreaService.list(areaId, requireLogin(session)));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute SubArea subArea, HttpSession session) {
        subAreaService.save(subArea, requireLogin(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        subAreaService.remove(id, requireLogin(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        subAreaService.updateStatus(id, status, requireLogin(session));
        return Result.ok("状态已更新", null);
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
