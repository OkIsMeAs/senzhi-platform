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
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;
import com.senzhi.module.kn.service.SuggestService;
import com.senzhi.module.kn.util.KnRoleUtil;

/**
 * 物种建议：专家提交、管理员审核，全部接口仅管理员与专家可用。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/suggest")
@RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
public class SuggestController {

    @Autowired
    private SuggestService suggestService;

    /** 打开左侧菜单中的“物种建议”页面。 */
    @GetMapping("")
    public String pageView() {
        return "kn/suggest";
    }

    /** 为物种建议表格分页，查询范围由当前账号的审核权限决定。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpeciesSuggest>> page(@ModelAttribute SuggestQuery query, HttpSession session) {
        LoginUser user = currentUser(session);
        // 专家可以提交建议，但只能查询本人的记录。审核人员可以按提交人筛选。
        if (!KnRoleUtil.canReviewSuggestions(user)) {
            query.setSubmitterId(user.getId());
        }
        return Result.ok(suggestService.page(query));
    }

    /** 以当前登录用户身份提交对已发布物种的修改建议，初始状态为待审。 */
    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@ModelAttribute KnSpeciesSuggest suggest, HttpSession session) {
        suggestService.submit(suggest, currentId(session));
        return Result.ok("建议已提交，等待审核", null);
    }

    /** 审核权限比类上的访问权限更窄，只有管理员和超级管理员能给出审核结果。 */
    @PostMapping("/audit")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN})
    public Result<Void> audit(@RequestParam("id") Long id,
                              @RequestParam("auditStatus") String auditStatus,
                              @RequestParam(value = "auditOpinion", required = false) String auditOpinion,
                              HttpSession session) {
        suggestService.audit(id, auditStatus, auditOpinion, currentId(session));
        return Result.ok("审核完成", null);
    }

    /** 删除单条待审建议，专家只能删除自己提交的记录。 */
    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        LoginUser user = currentUser(session);
        suggestService.remove(id, user.getId(), KnRoleUtil.canReviewSuggestions(user));
        return Result.ok("删除成功", null);
    }

    /** 按删除权限和审核状态逐条检查选中的建议，并记录失败原因。 */
    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<BatchResult> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        LoginUser user = currentUser(session);
        return Result.ok(suggestService.batchRemove(ids, user.getId(), KnRoleUtil.canReviewSuggestions(user)));
    }

    private Long currentId(HttpSession session) {
        return currentUser(session).getId();
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
