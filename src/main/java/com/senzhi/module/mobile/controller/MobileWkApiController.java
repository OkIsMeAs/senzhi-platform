package com.senzhi.module.mobile.controller;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.MobileAuthInterceptor;
import com.senzhi.common.Result;
import com.senzhi.module.wk.service.WkAcceptanceService;
import com.senzhi.module.wk.service.WkTaskService;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.vo.WkTaskVO;

/**
 * 移动端野外任务接口：我的任务、任务详情、接收、拒收、开始、提交验收。
 * 权限口径与 PC 端一致：管理三角色可看全部，野外队员只能操作分派给本人的任务。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
@Controller
@RequestMapping("/api/wk")
public class MobileWkApiController {

    @Autowired
    private WkTaskService wkTaskService;

    @Autowired
    private WkAcceptanceService wkAcceptanceService;

    /** 我的任务：待接收、待开始、进行中、需整改四种状态。 */
    @GetMapping("/task/mine")
    @ResponseBody
    public Result<List<WkTaskVO>> mine(@RequestParam(value = "limit", required = false) Integer limit,
                                       HttpServletRequest request) {
        LoginUser loginUser = current(request);
        List<String> statuses = new ArrayList<String>();
        statuses.add(WkConstants.TASK_PENDING_ACCEPT);
        statuses.add(WkConstants.TASK_WAIT_START);
        statuses.add(WkConstants.TASK_RUNNING);
        statuses.add(WkConstants.TASK_NEED_FIX);
        return Result.ok(wkTaskService.listByExecutor(loginUser.getId(), statuses,
                limit == null ? 50 : limit.intValue()));
    }

    @GetMapping("/task/detail")
    @ResponseBody
    public Result<WkTaskVO> detail(@RequestParam("id") Long id, HttpServletRequest request) {
        LoginUser loginUser = current(request);
        WkTaskVO task = wkTaskService.detail(id);
        checkOwner(loginUser, task);
        return Result.ok(task);
    }

    @PostMapping("/task/accept")
    @ResponseBody
    public Result<Void> accept(@RequestParam("id") Long id, HttpServletRequest request) {
        LoginUser loginUser = current(request);
        checkOwner(loginUser, wkTaskService.detail(id));
        wkTaskService.updateStatus(id, WkConstants.TASK_WAIT_START, loginUser.getId());
        return Result.ok("已接收任务", null);
    }

    @PostMapping("/task/reject")
    @ResponseBody
    public Result<Void> reject(@RequestParam("id") Long id, HttpServletRequest request) {
        LoginUser loginUser = current(request);
        checkOwner(loginUser, wkTaskService.detail(id));
        wkTaskService.updateStatus(id, WkConstants.TASK_REJECTED, loginUser.getId());
        return Result.ok("已拒收任务", null);
    }

    @PostMapping("/task/start")
    @ResponseBody
    public Result<Void> start(@RequestParam("id") Long id, HttpServletRequest request) {
        LoginUser loginUser = current(request);
        checkOwner(loginUser, wkTaskService.detail(id));
        wkTaskService.updateStatus(id, WkConstants.TASK_RUNNING, loginUser.getId());
        return Result.ok("任务已开始", null);
    }

    @PostMapping("/task/submit")
    @ResponseBody
    public Result<Long> submit(@RequestParam("id") Long id,
                               @RequestParam(value = "exceptionDesc", required = false) String exceptionDesc,
                               HttpServletRequest request) {
        LoginUser loginUser = current(request);
        checkOwner(loginUser, wkTaskService.detail(id));
        return Result.ok("已提交验收", wkAcceptanceService.submit(id, exceptionDesc, loginUser.getId()));
    }

    private LoginUser current(HttpServletRequest request) {
        LoginUser loginUser = (LoginUser) request.getAttribute(MobileAuthInterceptor.LOGIN_USER_ATTR);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }

    /** 管理三角色不受执行人限制，其余角色只能操作自己名下的任务。 */
    private void checkOwner(LoginUser loginUser, WkTaskVO task) {
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在或已删除");
        }
        if (isManager(loginUser)) {
            return;
        }
        if (task.getExecutorId() == null || !task.getExecutorId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能操作分派给自己的任务");
        }
    }

    private boolean isManager(LoginUser loginUser) {
        List<String> roles = loginUser.getRoleCodes();
        if (roles == null) {
            return false;
        }
        return roles.contains("ROLE_SUPER_ADMIN") || roles.contains("ROLE_ADMIN")
                || roles.contains("ROLE_ORG_MANAGER");
    }
}