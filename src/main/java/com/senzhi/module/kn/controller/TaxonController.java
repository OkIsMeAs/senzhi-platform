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
import com.senzhi.common.RequireRole;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;
import com.senzhi.module.kn.service.TaxonService;

/**
 * 分类体系：树、列表、详情、保存、删除与启停。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/taxon")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_EXPERT"})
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

    @GetMapping("/list")
    @ResponseBody
    public Result<List<KnTaxon>> list(@ModelAttribute TaxonQuery query) {
        return Result.ok(taxonService.list(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<KnTaxon> detail(@RequestParam("id") Long id) {
        return Result.ok(taxonService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute KnTaxon taxon, HttpSession session) {
        taxonService.save(taxon, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        taxonService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        taxonService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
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
