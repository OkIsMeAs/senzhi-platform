package com.senzhi.module.wk.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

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
import com.senzhi.module.wk.query.WkAcceptQuery;
import com.senzhi.module.wk.service.WkAcceptanceService;
import com.senzhi.module.wk.vo.WkAcceptanceVO;

/**
 * 成果验收接口：验收记录查询、给出验收结论、删除。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/wk/accept")
@RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class WkAcceptController {

    @Autowired
    private WkAcceptanceService wkAcceptanceService;

    @GetMapping("")
    public String pageView() {
        return "wk/accept/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<WkAcceptanceVO>> page(@ModelAttribute WkAcceptQuery query) {
        return Result.ok(wkAcceptanceService.page(query));
    }

    @GetMapping("/list")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<List<WkAcceptanceVO>> list(@RequestParam("taskId") Long taskId) {
        return Result.ok(wkAcceptanceService.listByTask(taskId));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<WkAcceptanceVO> detail(@RequestParam("id") Long id) {
        return Result.ok(wkAcceptanceService.detail(id));
    }

    @PostMapping("/check")
    @ResponseBody
    public Result<Void> check(@RequestParam("id") Long id,
                              @RequestParam("checkResult") String checkResult,
                              @RequestParam(value = "checkOpinion", required = false) String checkOpinion,
                              HttpSession session) {
        wkAcceptanceService.check(id, checkResult, checkOpinion, currentId(session));
        return Result.ok("验收结论已提交", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        wkAcceptanceService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("批量删除完成", wkAcceptanceService.batchRemove(Arrays.asList(ids), currentId(session)));
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
