package com.senzhi.module.cm.controller;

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
import com.senzhi.module.cm.pojo.CmComment;
import com.senzhi.module.cm.query.CommentQuery;
import com.senzhi.module.cm.service.CommentService;
import java.util.List;


/**
 * 评论：按帖子列表、发表、删除与隐藏。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Controller
@RequestMapping("/cm/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("/list")
    @ResponseBody
    public Result<List<CmComment>> list(@RequestParam("postId") Long postId) {
        return Result.ok(commentService.listByPost(postId));
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<CmComment>> page(@ModelAttribute CommentQuery query) {
        return Result.ok(commentService.page(query));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute CmComment comment, HttpSession session) {
        commentService.save(comment, currentUser(session).getId());
        return Result.ok("评论成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        commentService.remove(id, currentUser(session).getId());
        return Result.ok("已删除", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id, @RequestParam("status") String status,
                                     HttpSession session) {
        commentService.updateStatus(id, status, currentUser(session).getId());
        return Result.ok("状态已更新", null);
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new com.senzhi.common.BusinessException(com.senzhi.common.ErrorCode.NOT_LOGIN, "请先登录");
        }
        return user;
    }

    private boolean isAdmin(LoginUser user) {
        return user.getRoleCodes().contains("ROLE_ADMIN") || user.getRoleCodes().contains("ROLE_SUPER_ADMIN");
    }
}
