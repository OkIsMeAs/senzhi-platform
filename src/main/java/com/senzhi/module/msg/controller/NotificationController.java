package com.senzhi.module.msg.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.msg.pojo.MsgNotification;
import com.senzhi.module.msg.query.NotificationQuery;
import com.senzhi.module.msg.service.NotificationService;
import java.util.List;


/**
 * 站内通知：我的通知、未读数、已读与删除。
 * 模块：msg　作者：M5　日期：2026-12-09
 */
@Controller
@RequestMapping("/msg/notice")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("")
    public String pageView() {
        return "msg/notice";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<MsgNotification>> page(@ModelAttribute NotificationQuery query, HttpSession session) {
        query.setReceiverId(currentId(session));
        return Result.ok(notificationService.page(query));
    }

    @GetMapping("/unread")
    @ResponseBody
    public Result<Integer> unread(HttpSession session) {
        return Result.ok(notificationService.countUnread(currentId(session)));
    }

    @PostMapping("/read")
    @ResponseBody
    public Result<Void> read(@RequestParam("id") Long id, HttpSession session) {
        notificationService.updateRead(id, currentId(session));
        return Result.ok("已读", null);
    }

    @PostMapping("/readAll")
    @ResponseBody
    public Result<Void> readAll(HttpSession session) {
        notificationService.updateReadAll(currentId(session));
        return Result.ok("全部已读", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        notificationService.remove(id, currentId(session));
        return Result.ok("已删除", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Void> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        notificationService.batchRemove(ids, currentId(session));
        return Result.ok("批量删除完成", null);
    }

    private Long currentId(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new com.senzhi.common.BusinessException(com.senzhi.common.ErrorCode.NOT_LOGIN, "请先登录");
        }
        return user.getId();
    }
}
