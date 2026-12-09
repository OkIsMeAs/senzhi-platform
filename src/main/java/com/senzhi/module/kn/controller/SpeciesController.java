package com.senzhi.module.kn.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.kn.util.KnRoleUtil;

/**
 * 物种档案：分页、详情、保存、删除、批量删除、审核与首页推荐。
 * 读接口对全部登录用户开放，非维护角色只能看到已发布物种；写接口仅管理员与专家可用。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/species")
public class SpeciesController {

    @Autowired
    private SpeciesService speciesService;

    @GetMapping("")
    public String pageView() {
        return "kn/species";
    }

    @GetMapping("/detailView")
    public String detailView() {
        return "kn/speciesDetail";
    }

    @GetMapping("/jstl")
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public String jstlView(@ModelAttribute SpeciesQuery query, Model model) {
        model.addAttribute("query", query);
        model.addAttribute("page", speciesService.page(query));
        return "kn/speciesJstl";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> page(@ModelAttribute SpeciesQuery query, HttpSession session) {
        PageResult<KnSpecies> page = KnRoleUtil.canManage(currentUser(session))
                ? speciesService.page(query) : speciesService.pagePublished(query);
        return Result.ok(page);
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<KnSpecies> detail(@RequestParam("id") Long id, HttpSession session) {
        KnSpecies species = KnRoleUtil.canManage(currentUser(session))
                ? speciesService.detail(id) : speciesService.detailPublished(id);
        return Result.ok(species);
    }

    @PostMapping("/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> save(@ModelAttribute KnSpecies species, HttpSession session) {
        speciesService.save(species, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        speciesService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(speciesService.batchRemove(ids, currentId(session)));
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("auditStatus") String auditStatus,
                                     HttpSession session) {
        speciesService.updateStatus(id, auditStatus, currentId(session));
        return Result.ok("状态已更新", null);
    }

    @PostMapping("/changeRecommend")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> changeRecommend(@RequestParam("id") Long id,
                                        @RequestParam("isRecommend") Integer isRecommend,
                                        @RequestParam(value = "recommendSort", required = false) Integer recommendSort,
                                        HttpSession session) {
        speciesService.changeRecommend(id, isRecommend, recommendSort, currentId(session));
        return Result.ok("推荐设置已更新", null);
    }

    @GetMapping("/recommend")
    @ResponseBody
    public Result<List<KnSpecies>> recommend(@RequestParam(value = "limit", defaultValue = "8") int limit) {
        return Result.ok(speciesService.listRecommend(limit));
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
