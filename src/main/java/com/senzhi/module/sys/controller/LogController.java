package com.senzhi.module.sys.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.module.sys.pojo.SysOperationLog;
import com.senzhi.module.sys.query.LogQuery;
import com.senzhi.module.sys.service.LogService;

/**
 * 操作日志：只读查询，不提供删除。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/log")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class LogController {

    @Autowired
    private LogService logService;

    @GetMapping("")
    public String pageView() {
        return "sys/log";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<SysOperationLog>> page(@ModelAttribute LogQuery query) {
        return Result.ok(logService.page(query));
    }
}
