package com.senzhi.module.sys.controller;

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
import com.senzhi.module.sys.pojo.SysInterfaceConfig;
import com.senzhi.module.sys.service.ConfigService;

/**
 * 接口配置：模型与地理服务地址管理，密钥脱敏。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/config")
@RequireRole({"ROLE_SUPER_ADMIN"})
public class ConfigController {

    @Autowired
    private ConfigService configService;

    @GetMapping("")
    public String pageView() {
        return "sys/config";
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<SysInterfaceConfig>> list(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return Result.ok(configService.list(keyword));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<SysInterfaceConfig> detail(@RequestParam("id") Long id) {
        return Result.ok(configService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Void> save(@ModelAttribute SysInterfaceConfig config, HttpSession session) {
        configService.save(config, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        configService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
