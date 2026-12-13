package com.senzhi.module.mobile.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.Result;
import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 移动端公告接口：最新公告列表、公告详情。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/api/notice")
public class MobileNoticeApiController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/latest")
    @ResponseBody
    public Result<List<SysNotice>> latest(@RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(noticeService.listLatest(limit == null ? 10 : limit.intValue()));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<SysNotice> detail(@RequestParam("id") Long id) {
        return Result.ok(noticeService.detail(id));
    }
}