package com.senzhi.module.stat.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.module.stat.service.StatService;

/**
 * 超管概览：统计卡片、图表与公告明细，数据全部来自数据库。
 * 模块：stat　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/stat/overview")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class StatController {

    @Autowired
    private StatService statService;

    @GetMapping("")
    public String pageView() {
        return "stat/overview";
    }

    @GetMapping("/data")
    @ResponseBody
    public Result<Map<String, Object>> data() {
        return Result.ok(statService.overview());
    }
}
