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
@Controller // 交由 Spring MVC 管理并处理 Web 请求
@RequestMapping("/idt/result") // 注册 路由 ("/idt/result")
public class IdentifyResultController { // 提供按任务获取候选结果的 Web 接口

    private static final String ROLE_ADMIN = "ROLE_ADMIN"; // 将「"ROLE_ADMIN"」保存到ROLE_ADMIN
    private static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN"; // 将「"ROLE_SUPER_ADMIN"」保存到ROLE_SUPER_ADMIN

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyResultService identifyResultService; // 声明用于保存identifyResultService的字段或局部变量 identifyResultService

    /** 某任务的候选结果，按排名升序；非管理员只能看本人任务。 */
    @GetMapping("/list") // 注册 GET 路由 ("/list")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<List<IdtResult>> list(@RequestParam("taskId") Long taskId, HttpSession session) { // 在权限范围内查询任务的候选结果
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER); // 将「(LoginUser) session.getAttribute(SessionKeys.LOGIN_USER)」保存到user
        if (user == null) { // 检查 「user == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        List<String> roles = user.getRoleCodes(); // 将roleCodes保存到roles
        boolean admin = roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN)); // 将「roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN))」保存到是否具有管理员权限（admin）
        return Result.ok(identifyResultService.list(taskId, user.getId(), admin)); // 将 「identifyResultService.list(taskId, user.getId(), admin)」 包装成成功响应并返回
    } // 结束当前代码块
} // 结束当前代码块
