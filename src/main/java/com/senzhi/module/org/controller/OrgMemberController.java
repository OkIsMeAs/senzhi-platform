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
import com.senzhi.module.org.pojo.OrgMember;
import com.senzhi.module.org.service.OrgService;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.org.service.M8Batch;
import com.senzhi.module.org.vo.AccountOption;

/**
 * org 模块，单位成员页面及两端共用接口。
 * @author M8
 * @since 2026-12-08
 */
@Controller
@RequestMapping("/org/member")
public class OrgMemberController {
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
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    public String list(@RequestParam(value = "view", required = false) String view, HttpSession session, Model model) {
        M8Actor actor = M8Actor.from(session);
        model.addAttribute("orgMemberWrite", actor.canWrite());
        model.addAttribute("orgMemberCreate", actor.canWrite());
        return "form".equals(view) ? "org/member/form" : "org/member/list";
    }

    /**
     * 为当前写操作生成一次性令牌。
     * @param session 当前会话
     * @param response 当前响应
     * @return 新令牌
     * @throws BusinessException 当前身份没有写权限
     */
    @GetMapping(value = "/list", params = {"token=1", "!options"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<String> formToken(HttpSession session, HttpServletResponse response) {
        if (!M8Actor.from(session).canWrite()) {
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
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    public String detailView(HttpSession session, Model model) {
        model.addAttribute("orgMemberWrite", M8Actor.from(session).canWrite());
        return "org/member/detail";
    }

    /**
     * 分页读取已授权的单位成员。
     * @param query 筛选与分页参数
     * @param session 当前会话
     * @return 统一分页响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping("/page")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<PageResult<OrgMember>> page(M8Query query, HttpSession session) {
        return Result.ok(service.pageOrgMember(query, M8Actor.from(session)));
    }

    /**
     * 读取一条已授权的单位成员。
     * @param id 记录主键
     * @param session 当前会话
     * @return 统一详情响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/detail", params = "!view")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<OrgMember> detail(@RequestParam(value = "id", required = false) Long id, HttpSession session) {
        return Result.ok(service.findOrgMember(id, M8Actor.from(session)));
    }

    /**
     * 保存单位成员。
     * @param row 表单字段
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 保存记录的主键
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/save")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<Long> save(OrgMember row, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        return Result.ok(service.saveOrgMember(row, M8Actor.from(session)));
    }

    /**
     * 移除单条单位成员。
     * @param id 记录主键
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 统一操作响应
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/remove")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<Void> remove(@RequestParam(value = "id", required = false) Long id, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        service.removeOrgMember(id, M8Actor.from(session));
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
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<BatchResult> batchRemove(@RequestParam(value = "ids", required = false) List<Long> ids, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        M8Actor actor = M8Actor.from(session);
        return Result.ok(M8Batch.execute(ids, id -> service.removeOrgMember(id, actor)));
    }

    /**
     * 在添加成员前搜索可选择的已有账号。
     * @param orgId 目标单位主键
     * @param keyword 账号或姓名关键词
     * @param session 当前会话
     * @return 最多二十个候选账号
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/list", params = "options=1")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<List<AccountOption>> listOptions(@RequestParam(value = "orgId", required = false) Long orgId, @RequestParam(value = "keyword", required = false) String keyword, HttpSession session) {
        return Result.ok(service.listAccountOptions(orgId, keyword, M8Actor.from(session)));
    }

}
