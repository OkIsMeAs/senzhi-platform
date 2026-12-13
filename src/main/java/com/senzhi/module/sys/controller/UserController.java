package com.senzhi.module.sys.controller;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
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
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.query.UserQuery;
import com.senzhi.module.sys.service.UserService;

/**
 * 账号管理：分页、详情、保存、删除、批量删除、启停、导出。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/user")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("")
    public String pageView() {
        return "sys/user";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<SysUser>> page(@ModelAttribute UserQuery query) {
        return Result.ok(userService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<SysUser> detail(@RequestParam("id") Long id) {
        return Result.ok(userService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute SysUser user,
                             @RequestParam(value = "rawPassword", required = false) String rawPassword,
                             @RequestParam(value = "roleIds", required = false) Long[] roleIds,
                             HttpSession session) {
        List<Long> ids = roleIds == null ? null : Arrays.asList(roleIds);
        userService.save(user, rawPassword, ids, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        userService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Void> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        userService.batchRemove(Arrays.asList(ids), currentId(session));
        return Result.ok("批量删除完成", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        userService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
    }

    /** 批量启用/禁用：ids 为主键逗号串，与 sz.batch 组件约定一致。 */
    @PostMapping("/batchStatus")
    @ResponseBody
    public Result<Void> batchStatus(@RequestParam("ids") String ids,
                                    @RequestParam("status") String status,
                                    HttpSession session) {
        List<Long> idList = parseIds(ids);
        userService.batchUpdateStatus(idList, status, currentId(session));
        return Result.ok("已更新 " + idList.size() + " 个账号", null);
    }

    @GetMapping("/export")
    public void export(@ModelAttribute UserQuery query, HttpServletResponse response) throws Exception {
        List<SysUser> list = userService.listForExport(query);
        response.setContentType("text/csv;charset=UTF-8");
        String fileName = "users_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".csv";
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("学号工号,登录名,姓名,邮箱,手机号,状态,创建时间");
        for (SysUser user : list) {
            StringBuilder line = new StringBuilder();
            line.append(csv(user.getUserNo())).append(',')
                .append(csv(user.getUsername())).append(',')
                .append(csv(user.getRealName())).append(',')
                .append(csv(user.getEmail())).append(',')
                .append(csv(user.getPhone())).append(',')
                .append(csv(user.getStatus())).append(',')
                .append(csv(user.getCreateTime() == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(user.getCreateTime())));
            writer.println(line.toString());
        }
        writer.flush();
    }

    private String csv(String text) {
        if (text == null) {
            return "";
        }
        if (text.indexOf(',') >= 0 || text.indexOf('"') >= 0) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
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
