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
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;
import com.senzhi.module.kn.service.TaxonService;
import com.senzhi.module.kn.util.KnRoleUtil;

/**
 * 分类体系：树、列表、详情、保存、删除与启停。
 * 读接口对全部登录用户开放，非维护角色只能看到启用中的节点；写接口仅管理员与专家可用。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/taxon")
public class TaxonController {

    @Autowired
    private TaxonService taxonService;

    @GetMapping("")
    public String pageView() {
        return "kn/taxon";
    }

    @GetMapping("/tree")
    @ResponseBody
    public Result<List<KnTaxon>> tree() {
        return Result.ok(taxonService.tree());
    }

    @GetMapping("/children")
    @ResponseBody
    public Result<List<KnTaxon>> children(@RequestParam(value = "parentId", defaultValue = "0") Long parentId) {
        return Result.ok(taxonService.children(parentId));
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<KnTaxon>> list(@ModelAttribute TaxonQuery query, HttpSession session) {
        List<KnTaxon> list = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.list(query) : taxonService.listEnabled(query);
        return Result.ok(list);
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnTaxon>> page(@ModelAttribute TaxonQuery query, HttpSession session) {
        PageResult<KnTaxon> page = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.page(query) : taxonService.pageEnabled(query);
        return Result.ok(page);
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<KnTaxon> detail(@RequestParam("id") Long id, HttpSession session) {
        KnTaxon taxon = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.detail(id) : taxonService.detailEnabled(id);
        return Result.ok(taxon);
    }

    @GetMapping("/ancestors")
    @ResponseBody
    public Result<List<KnTaxon>> ancestors(@RequestParam("id") Long id, HttpSession session) {
        if (!KnRoleUtil.canManage(currentUser(session))) {
            taxonService.detailEnabled(id);
        }
        return Result.ok(taxonService.ancestors(id));
    }

    @PostMapping("/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> save(@ModelAttribute KnTaxon taxon, HttpSession session) {
        taxonService.save(taxon, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        taxonService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(taxonService.batchRemove(ids, currentId(session)));
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        taxonService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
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
