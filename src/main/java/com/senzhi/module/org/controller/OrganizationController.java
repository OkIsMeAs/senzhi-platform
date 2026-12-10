package com.senzhi.module.org.controller;

import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.senzhi.common.RequireRole;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.org.vo.BatchResult;
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.module.org.pojo.Organization;
import com.senzhi.module.org.service.OrgService;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.org.service.M8Batch;

/**
 * org 模块，单位页面及两端共用接口。
 * @author M8
 * @since 2026-12-08
 */
@Controller
@RequestMapping("/org/organization")
public class OrganizationController {
    @Autowired
    private OrgService service;

    /**
     * 打开列表或编辑页。
     * @param view 视图选择
     * @param session 当前会话
     * @param model 页面模型
     * @return 逻辑视图名
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/list", params = {"!options", "!token"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    public String list(@RequestParam(value = "view", required = false) String view, HttpSession session, Model model) {
        M8Actor actor = M8Actor.from(session);
        model.addAttribute("orgOrganizationWrite", actor.canWrite());
        model.addAttribute("orgOrganizationSystem", actor.isSystemManager());
        model.addAttribute("orgOrganizationCreate", actor.isGlobal());
        return "form".equals(view) ? "org/organization/form" : "org/organization/list";
    }

    /**
     * 为当前写操作生成一次性令牌。
     * @param session 当前会话
     * @param response 当前响应
     * @return 新令牌
     * @throws BusinessException 当前身份没有写权限
     */
    @GetMapping(value = "/list", params = {"token=1", "!options"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN"})
    @ResponseBody
    public Result<String> formToken(HttpSession session, HttpServletResponse response) {
        if (!M8Actor.from(session).isSystemManager()) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "当前身份没有写权限");
        }
        response.setHeader("Cache-Control", "no-store");
        return Result.ok(M8FormTokens.issue(session));
    }

    /**
     * 打开详情页。
     * @param session 当前会话
     * @param model 页面模型
     * @return 逻辑视图名
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/detail", params = "view=1")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    public String detailView(HttpSession session, Model model) {
        M8Actor actor = M8Actor.from(session);
        model.addAttribute("orgOrganizationWrite", actor.canWrite());
        model.addAttribute("orgOrganizationSystem", actor.isSystemManager());
        return "org/organization/detail";
    }

    /**
     * 分页读取已授权的单位。
     * @param query 筛选与分页参数
     * @param session 当前会话
     * @return 统一分页响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping("/page")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<PageResult<Organization>> page(M8Query query, HttpSession session) {
        return Result.ok(service.pageOrganization(query, M8Actor.from(session)));
    }

    /**
     * 读取表单可选择的单位。
     * @param session 当前会话
     * @return 可写范围内的启用单位
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/list", params = "options=1")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<List<Organization>> options(HttpSession session) {
        return Result.ok(service.listOrganizationOptions(M8Actor.from(session)));
    }

    /**
     * 读取一条已授权的单位。
     * @param id 记录主键
     * @param session 当前会话
     * @return 统一详情响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/detail", params = "!view")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<Organization> detail(@RequestParam(value = "id", required = false) Long id, HttpSession session) {
        return Result.ok(service.findOrganization(id, M8Actor.from(session)));
    }

    /**
     * 保存单位。
     * @param row 表单字段
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 保存记录的主键
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/save")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN"})
    @ResponseBody
    public Result<Long> save(Organization row, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        return Result.ok(service.saveOrganization(row, M8Actor.from(session)));
    }

    /**
     * 移除单条单位。
     * @param id 记录主键
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 统一操作响应
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/remove")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN"})
    @ResponseBody
    public Result<Void> remove(@RequestParam(value = "id", required = false) Long id, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        service.removeOrganization(id, M8Actor.from(session));
        return Result.ok(null);
    }

    /**
     * 在相同业务规则下逐项移除。
     * @param ids 选中的记录主键
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 逐项批量结果
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/batchRemove")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN"})
    @ResponseBody
    public Result<BatchResult> batchRemove(@RequestParam(value = "ids", required = false) List<Long> ids, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        M8Actor actor = M8Actor.from(session);
        return Result.ok(M8Batch.execute(ids, id -> service.removeOrganization(id, actor)));
    }

}
