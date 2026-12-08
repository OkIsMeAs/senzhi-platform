package com.senzhi.module.idt.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.idt.pojo.IdtResult;
import com.senzhi.module.idt.service.IdentifyResultService;

/**
 * 识别结果查询：某任务的候选结果。结果只读，没有修改入口。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Controller
@RequestMapping("/idt/result")
public class IdentifyResultController {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";

    @Autowired
    private IdentifyResultService identifyResultService;

    /** 某任务的候选结果，按排名升序；非管理员只能看本人任务。 */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<IdtResult>> list(@RequestParam("taskId") Long taskId, HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        List<String> roles = user.getRoleCodes();
        boolean admin = roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN));
        return Result.ok(identifyResultService.list(taskId, user.getId(), admin));
    }
}
