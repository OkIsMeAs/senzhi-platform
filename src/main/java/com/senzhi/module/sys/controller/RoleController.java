package com.senzhi.module.sys.controller;

import java.util.Arrays;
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
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.sys.pojo.SysRole;
import com.senzhi.module.sys.service.RoleService;
import com.senzhi.module.sys.service.UserRoleService;

/**
 * 角色管理：列表、保存、删除、启停、给账号授权。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/role")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserRoleService userRoleService;

    @GetMapping("")
    public String pageView() {
        return "sys/role";
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<SysRole>> list(@RequestParam(value = "keyword", required = false) String keyword) {
        return Result.ok(roleService.list(keyword));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<SysRole> detail(@RequestParam("id") Long id) {
        return Result.ok(roleService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute SysRole role, HttpSession session) {
        roleService.save(role, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        roleService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        roleService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
    }

    /** 批量启用/停用：ids 为主键逗号串，与 sz.batch 组件约定一致。 */
    @PostMapping("/batchStatus")
    @ResponseBody
    public Result<Void> batchStatus(@RequestParam("ids") String ids,
                                    @RequestParam("status") String status,
                                    HttpSession session) {
        List<Long> idList = parseIds(ids);
        roleService.batchUpdateStatus(idList, status, currentId(session));
        return Result.ok("已更新 " + idList.size() + " 个角色", null);
    }

    @PostMapping("/grant")
    @ResponseBody
    public Result<Void> grant(@RequestParam("userId") Long userId,
                              @RequestParam(value = "roleIds", required = false) Long[] roleIds,
                              HttpSession session) {
        List<Long> ids = roleIds == null ? null : Arrays.asList(roleIds);
        userRoleService.resetRoles(userId, ids, currentId(session));
        return Result.ok("授权已保存", null);
    }

    /** 逗号串转主键列表，非法片段直接跳过。 */
    private List<Long> parseIds(String ids) {
        List<Long> list = new java.util.ArrayList<Long>();
        if (ids == null) {
            return list;
        }
        String[] parts = ids.split(",");
        for (int i = 0; i < parts.length; i++) {
            String text = parts[i] == null ? "" : parts[i].trim();
            if (text.length() == 0) {
                continue;
            }
            try {
                list.add(Long.valueOf(text));
            } catch (NumberFormatException e) {
                continue;
            }
        }
        return list;
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
