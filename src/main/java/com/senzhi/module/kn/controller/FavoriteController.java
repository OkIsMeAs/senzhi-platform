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
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;
import com.senzhi.module.kn.service.FavoriteService;

/**
 * 物种收藏：切换收藏与我的收藏。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/favorite")
public class FavoriteController {


    @Autowired
    private FavoriteService favoriteService;


    @PostMapping("/change")
    @ResponseBody
    public Result<Boolean> change(@RequestParam("speciesId") Long speciesId, HttpSession session) {
        boolean favorited = favoriteService.changeFavorite(speciesId, currentId(session));
        return Result.ok(favorited ? "已收藏" : "已取消收藏", Boolean.valueOf(favorited));
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<KnSpeciesFavorite>> list(HttpSession session) {
        return Result.ok(favoriteService.listMine(currentId(session)));
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
