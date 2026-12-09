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
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;
import com.senzhi.module.cm.service.PostService;
import java.util.List;


/**
 * 社区帖子：列表、详情、发文、提交审核、点赞与精选。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Controller
@RequestMapping("/cm/post")
public class PostController {

    @Autowired
    private PostService postService;

    @GetMapping("")
    public String pageView() {
        return "cm/post";
    }

    @GetMapping("/detailView")
    public String detailView() {
        return "cm/postDetail";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<CmPost>> page(@ModelAttribute PostQuery query, HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (!isAdmin(user == null ? new LoginUser() : user) && query.getAuthorId() == null) {
            query.setOnlyPublished(Boolean.TRUE);
        }
        return Result.ok(postService.page(query));
    }

    @GetMapping("/mine")
    @ResponseBody
    public Result<PageResult<CmPost>> mine(@ModelAttribute PostQuery query, HttpSession session) {
        query.setAuthorId(currentUser(session).getId());
        query.setOnlyPublished(null);
        return Result.ok(postService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<CmPost> detail(@RequestParam("id") Long id, HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        postService.updateView(id);
        return Result.ok(postService.detail(id, user == null ? null : user.getId()));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute CmPost post, HttpSession session) {
        postService.save(post, currentUser(session).getId());
        return Result.ok("保存成功", null);
    }

    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@RequestParam("id") Long id, HttpSession session) {
        postService.submit(id, currentUser(session).getId());
        return Result.ok("已提交审核", null);
    }

    @PostMapping("/changeLike")
    @ResponseBody
    public Result<Boolean> changeLike(@RequestParam("id") Long id, HttpSession session) {
        return Result.ok(postService.changeLike(id, currentUser(session).getId()));
    }

    @PostMapping("/featured")
    @ResponseBody
    public Result<Void> featured(@RequestParam("id") Long id, @RequestParam("isFeatured") Integer isFeatured,
                                 HttpSession session) {
        postService.updateFeatured(id, isFeatured, currentUser(session).getId());
        return Result.ok("精选设置已更新", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        postService.remove(id, currentUser(session).getId());
        return Result.ok("已删除", null);
    }

    @GetMapping("/featuredList")
    @ResponseBody
    public Result<List<CmPost>> featuredList(@RequestParam(value = "limit", defaultValue = "6") int limit) {
        return Result.ok(postService.listFeatured(limit));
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
