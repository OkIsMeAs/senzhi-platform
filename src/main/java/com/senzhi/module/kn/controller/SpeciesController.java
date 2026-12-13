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

    /** 返回物种档案页面视图，列表数据由页面脚本再调 /page 获取。 */
    @GetMapping("")
    public String pageView() {
        return "kn/species";
    }

    /** 返回物种详情页面视图。 */
    @GetMapping("/detailView")
    public String detailView() {
        return "kn/speciesDetail";
    }

    /** JSTL 演示页：服务端直接塞入分页结果，仅维护角色可访问。 */
    @GetMapping("/jstl")
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public String jstlView(@ModelAttribute SpeciesQuery query, Model model) {
        model.addAttribute("query", query);
        model.addAttribute("page", speciesService.page(query));
        return "kn/speciesJstl";
    }
    /** 列表接口：维护角色可查全部状态，其余角色强制只出已发布，权限判断不依赖前端。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnSpecies>> page(@ModelAttribute SpeciesQuery query, HttpSession session) {
        PageResult<KnSpecies> page = KnRoleUtil.canManage(currentUser(session))
                ? speciesService.page(query) : speciesService.pagePublished(query);
        return Result.ok(page);
    }

    /** 详情接口：维护角色可看草稿与驳回条目，其余角色只能看已发布且分类可见的物种。 */
    @GetMapping("/detail")
    @ResponseBody
    public Result<KnSpecies> detail(@RequestParam("id") Long id, HttpSession session) {
        KnSpecies species = KnRoleUtil.canManage(currentUser(session))
                ? speciesService.detail(id) : speciesService.detailPublished(id);
        return Result.ok(species);
    }

    /** 新增与编辑共用：id 为空走新增，否则走更新，校验与状态初始化都在服务层完成。 */
    @PostMapping("/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> save(@ModelAttribute KnSpecies species, HttpSession session) {
        speciesService.save(species, currentId(session));
        return Result.ok("保存成功", null);
    }

    /** 单条逻辑删除。 */
    @PostMapping("/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        speciesService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    /** 批量逻辑删除：逐条处理，返回成功数与失败明细，部分失败不回滚已删项。 */
    @PostMapping("/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(speciesService.batchRemove(ids, currentId(session)));
    }

    /** 审核状态流转：只接受 DRAFT/PENDING/PUBLISHED/REJECTED 四个值。 */
    @PostMapping("/updateStatus")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("auditStatus") String auditStatus,
                                     HttpSession session) {
        speciesService.updateStatus(id, auditStatus, currentId(session));
        return Result.ok("状态已更新", null);
    }

    /** 首页推荐开关：只有已发布物种可以置为推荐。 */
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

    /** 首页推荐列表，公开可读，只返回已发布且分类可见的物种。 */
    @GetMapping("/recommend")
    @ResponseBody
    public Result<List<KnSpecies>> recommend(@RequestParam(value = "limit", defaultValue = "8") int limit) {
        return Result.ok(speciesService.listRecommend(limit));
    }

    /** 取当前登录人主键，作为创建人、更新人与操作人写入。 */
    private Long currentId(HttpSession session) {
        return currentUser(session).getId();
    }

    /** 取登录态，未登录直接抛“登录已失效”，由全局异常处理转成 401。 */
    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
