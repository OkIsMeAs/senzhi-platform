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
import com.senzhi.module.wk.pojo.WkSortie;
import com.senzhi.module.wk.query.WkSortieQuery;
import com.senzhi.module.wk.service.WkSortieService;
import com.senzhi.module.wk.util.WkDateUtil;
import com.senzhi.module.wk.vo.WkSortieVO;

/**
 * 无人机架次接口：列表、详情、保存、状态、删除与批量删除。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/wk/sortie")
@RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class WkSortieController {

    @Autowired
    private WkSortieService wkSortieService;

    @GetMapping("")
    public String pageView() {
        return "wk/sortie/list";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<WkSortieVO>> page(@ModelAttribute WkSortieQuery query) {
        return Result.ok(wkSortieService.page(query));
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<WkSortieVO>> list(@RequestParam("taskId") Long taskId) {
        return Result.ok(wkSortieService.listByTask(taskId));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<WkSortieVO> detail(@RequestParam("id") Long id) {
        return Result.ok(wkSortieService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Long> save(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam("taskId") Long taskId,
                             @RequestParam("sortieNo") String sortieNo,
                             @RequestParam("droneNo") String droneNo,
                             @RequestParam("pilotId") Long pilotId,
                             @RequestParam("takeoffTime") String takeoffTime,
                             @RequestParam(value = "landingTime", required = false) String landingTime,
                             @RequestParam(value = "photoCount", required = false) Integer photoCount,
                             @RequestParam(value = "coverageDesc", required = false) String coverageDesc,
                             @RequestParam(value = "status", required = false) String status,
                             HttpSession session) {
        WkSortie sortie = new WkSortie();
        sortie.setId(id);
        sortie.setTaskId(taskId);
        sortie.setSortieNo(sortieNo);
        sortie.setDroneNo(droneNo);
        sortie.setPilotId(pilotId);
        sortie.setTakeoffTime(WkDateUtil.parse(takeoffTime));
        sortie.setLandingTime(WkDateUtil.parse(landingTime));
        sortie.setPhotoCount(photoCount);
        sortie.setCoverageDesc(coverageDesc);
        sortie.setStatus(status);
        return Result.ok("保存成功", wkSortieService.save(sortie, currentId(session)));
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        wkSortieService.updateStatus(id, status, currentId(session));
        return Result.ok("状态已更新", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    @RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        wkSortieService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    @RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("批量删除完成", wkSortieService.batchRemove(Arrays.asList(ids), currentId(session)));
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
