package com.senzhi.module.stat.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.module.stat.service.StatService;

/**
 * 超管概览：筛选条件 + 统计卡片 + 图表 + 观测明细，数据全部来自数据库。
 * 筛选口径：日期区间、单位、作业区、物种类别；空值表示不限制。
 * 模块：stat　作者：M1　日期：2026-12-08（2026-12-13 补筛选）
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
    public Result<Map<String, Object>> data(
            @RequestParam(value = "dateFrom", required = false) String dateFrom,
            @RequestParam(value = "dateTo", required = false) String dateTo,
            @RequestParam(value = "orgId", required = false) Long orgId,
            @RequestParam(value = "workareaId", required = false) Long workareaId,
            @RequestParam(value = "speciesCategory", required = false) String speciesCategory) {
        Map<String, Object> params = new HashMap<String, Object>();
        putIfPresent(params, "dateFrom", dateFrom);
        putIfPresent(params, "dateTo", dateTo);
        putIfPresent(params, "speciesCategory", speciesCategory);
        if (orgId != null) {
            params.put("orgId", orgId);
        }
        if (workareaId != null) {
            params.put("workareaId", workareaId);
        }
        return Result.ok(statService.overview(params));
    }

    private void putIfPresent(Map<String, Object> params, String key, String value) {
        if (value != null && value.trim().length() > 0) {
            params.put(key, value.trim());
        }
    }
}