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
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;
import com.senzhi.module.kn.service.SuggestService;

/**
 * 物种建议：专家提交、管理员审核。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/suggest")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_EXPERT"})
public class SuggestController {


    @Autowired
    private SuggestService suggestService;


    @GetMapping("")
    public String pageView() {
        return "kn/suggest";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpeciesSuggest>> page(@ModelAttribute SuggestQuery query) {
        return Result.ok(suggestService.page(query));
    }

    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@ModelAttribute KnSpeciesSuggest suggest, HttpSession session) {
        suggestService.submit(suggest, currentId(session));
        return Result.ok("建议已提交，等待审核", null);
    }

    @PostMapping("/audit")
    @ResponseBody
    public Result<Void> audit(@RequestParam("id") Long id,
                              @RequestParam("auditStatus") String auditStatus,
                              @RequestParam(value = "auditOpinion", required = false) String auditOpinion,
                              HttpSession session) {
        suggestService.audit(id, auditStatus, auditOpinion, currentId(session));
        return Result.ok("审核完成", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        suggestService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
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
