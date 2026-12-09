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
import java.util.Arrays;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.service.SpeciesService;

/**
 * 物种档案：分页、详情、保存、删除、批量删除、审核与首页推荐。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/species")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_EXPERT"})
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

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> page(@ModelAttribute SpeciesQuery query) {
        return Result.ok(speciesService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<KnSpecies> detail(@RequestParam("id") Long id) {
        return Result.ok(speciesService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute KnSpecies species, HttpSession session) {
        speciesService.save(species, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        speciesService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Void> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        speciesService.batchRemove(Arrays.asList(ids), currentId(session));
        return Result.ok("批量删除完成", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("auditStatus") String auditStatus,
                                     HttpSession session) {
        speciesService.updateStatus(id, auditStatus, currentId(session));
        return Result.ok("状态已更新", null);
    }

    @PostMapping("/changeRecommend")
    @ResponseBody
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
