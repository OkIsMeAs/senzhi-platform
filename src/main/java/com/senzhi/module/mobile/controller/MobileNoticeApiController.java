package com.senzhi.module.mobile.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.Result;
import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 移动端公告接口：最新公告列表、公告详情。
 * 游客白名单接口：/api/notice/** 允许匿名访问，但只下发已发布（PUBLISHED）公告，
 * 草稿与已下线公告对游客与登录用户一律不可见。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/api/notice")
public class MobileNoticeApiController {

    /** 公告已发布状态码，与 PC 端 NoticeServiceImpl 的发布动作保持一致。 */
    private static final String STATUS_PUBLISHED = "PUBLISHED";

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
        SysNotice notice = noticeService.detail(id);
        if (notice.getStatus() == null || !STATUS_PUBLISHED.equalsIgnoreCase(notice.getStatus())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "公告不存在或尚未发布");
        }
        return Result.ok(notice);
    }
}