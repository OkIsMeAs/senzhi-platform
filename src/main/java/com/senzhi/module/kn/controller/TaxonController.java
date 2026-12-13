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

    /** 返回分类体系页面视图，列表数据由页面脚本再调 /page 获取。 */
    @GetMapping("")
    public String pageView() {
        return "kn/taxon";
    }

    /** 一次性返回整棵启用树，供其他模块做下拉使用；页面分类树走 /children 懒加载。 */
    @GetMapping("/tree")
    @ResponseBody
    public Result<List<KnTaxon>> tree() {
        return Result.ok(taxonService.tree());
    }

    /**
     * 分类树懒加载入口：前端每展开一层就调一次。
     * parentId=0 返回根层；其余先查父节点再取它的启用子节点，父节点不存在或已停用时返回错误。
     */
    @GetMapping("/children")
    @ResponseBody
    public Result<List<KnTaxon>> children(@RequestParam(value = "parentId", defaultValue = "0") Long parentId) {
        return Result.ok(taxonService.children(parentId));
    }

    /** 平铺列表：维护角色可查停用节点，其余角色强制只出启用节点。 */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<KnTaxon>> list(@ModelAttribute TaxonQuery query, HttpSession session) {
        List<KnTaxon> list = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.list(query) : taxonService.listEnabled(query);
        return Result.ok(list);
    }

    /** 分页列表：按角色分流，浏览端强制只出启用节点。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<KnTaxon>> page(@ModelAttribute TaxonQuery query, HttpSession session) {
        PageResult<KnTaxon> page = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.page(query) : taxonService.pageEnabled(query);
        return Result.ok(page);
    }

    /** 节点详情：浏览端额外校验节点启用且无停用祖先。 */
    @GetMapping("/detail")
    @ResponseBody
    public Result<KnTaxon> detail(@RequestParam("id") Long id, HttpSession session) {
        KnTaxon taxon = KnRoleUtil.canManage(currentUser(session))
                ? taxonService.detail(id) : taxonService.detailEnabled(id);
        return Result.ok(taxon);
    }

    /** 祖先链：从界到当前节点，浏览端先用 detailEnabled 校验可见性再取整条链。 */
    @GetMapping("/ancestors")
    @ResponseBody
    public Result<List<KnTaxon>> ancestors(@RequestParam("id") Long id, HttpSession session) {
        if (!KnRoleUtil.canManage(currentUser(session))) {
            taxonService.detailEnabled(id);
        }
        return Result.ok(taxonService.ancestors(id));
    }

    /** 新增与编辑共用：id 为空走新增，否则走更新，层级与路径回写都在服务层完成。 */
    @PostMapping("/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> save(@ModelAttribute KnTaxon taxon, HttpSession session) {
        taxonService.save(taxon, currentId(session));
        return Result.ok("保存成功", null);
    }

    /** 单条逻辑删除：存在子节点或已挂靠物种时由服务层拒绝。 */
    @PostMapping("/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        taxonService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    /** 批量逻辑删除：逐条校验，返回成功数与失败明细。 */
    @PostMapping("/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemove(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(taxonService.batchRemove(ids, currentId(session)));
    }

    /** 启停节点：只接受 ENABLED/DISABLED；停用后其所有后代在浏览端一并隐藏。 */
    @PostMapping("/updateStatus")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        taxonService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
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
