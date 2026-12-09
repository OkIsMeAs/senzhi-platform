package com.senzhi.module.kn.controller;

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

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;
import com.senzhi.module.kn.query.FavoriteQuery;
import com.senzhi.module.kn.service.FavoriteService;

/**
 * 物种收藏：切换收藏与我的收藏，全部登录用户可用。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("")
    public String pageView() {
        return "kn/favorite";
    }

    @PostMapping("/change")
    @ResponseBody
    public Result<Boolean> change(@RequestParam("speciesId") Long speciesId, HttpSession session) {
        boolean favorited = favoriteService.changeFavorite(speciesId, currentId(session));
        return Result.ok(favorited ? "已收藏" : "已取消收藏", Boolean.valueOf(favorited));
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<Void> add(@RequestParam("speciesId") Long speciesId, HttpSession session) {
        favoriteService.addFavorite(speciesId, currentId(session));
        return Result.ok();
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("speciesId") Long speciesId, HttpSession session) {
        favoriteService.removeFavorite(speciesId, currentId(session));
        return Result.ok();
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<KnSpeciesFavorite>> list(HttpSession session) {
        return Result.ok(favoriteService.listMine(currentId(session)));
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpeciesFavorite>> page(@ModelAttribute FavoriteQuery query, HttpSession session) {
        query.setUserId(currentId(session));
        return Result.ok(favoriteService.pageMine(query));
    }

    @PostMapping("/batchCancel")
    @ResponseBody
    public Result<BatchResult> batchCancel(@RequestParam("speciesIds") List<Long> speciesIds, HttpSession session) {
        return Result.ok(favoriteService.batchCancel(speciesIds, currentId(session)));
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
