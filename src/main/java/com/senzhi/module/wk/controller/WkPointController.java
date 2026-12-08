package com.senzhi.module.wk.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.JsonUtil;
import com.senzhi.common.LoginUser;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.service.WkPlanPointService;
import com.senzhi.module.wk.vo.WkPlanPointVO;

/**
 * 计划点接口：按任务版本列出、单条保存、整版覆盖保存、删除与批量删除。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/wk/point")
@RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class WkPointController {

    @Autowired
    private WkPlanPointService wkPlanPointService;

    @GetMapping("/list")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<List<WkPlanPointVO>> list(@RequestParam("taskId") Long taskId,
                                            @RequestParam(value = "version", required = false) Integer version) {
        return Result.ok(wkPlanPointService.listByTask(taskId, version));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Long> save(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam("taskId") Long taskId,
                             @RequestParam("pointNo") String pointNo,
                             @RequestParam(value = "pointName", required = false) String pointName,
                             @RequestParam("longitude") Double longitude,
                             @RequestParam("latitude") Double latitude,
                             @RequestParam("radiusM") Integer radiusM,
                             @RequestParam(value = "photoMin", required = false) Integer photoMin,
                             @RequestParam(value = "photoMax", required = false) Integer photoMax,
                             @RequestParam(value = "sortNo", required = false) Integer sortNo,
                             HttpSession session) {
        WkPlanPoint point = new WkPlanPoint();
        point.setId(id);
        point.setTaskId(taskId);
        point.setPointNo(pointNo);
        point.setPointName(pointName);
        point.setLongitude(com.senzhi.module.wk.util.GeoMath.round6(longitude));
        point.setLatitude(com.senzhi.module.wk.util.GeoMath.round6(latitude));
        point.setRadiusM(radiusM);
        point.setPhotoMin(photoMin);
        point.setPhotoMax(photoMax);
        point.setSortNo(sortNo);
        return Result.ok("保存成功", wkPlanPointService.savePoint(point, currentId(session)));
    }

    @PostMapping("/saveBatch")
    @ResponseBody
    public Result<Void> saveBatch(@RequestParam("taskId") Long taskId,
                                  @RequestParam(value = "version", required = false) Integer version,
                                  @RequestParam("pointsJson") String pointsJson,
                                  HttpSession session) {
        WkPlanPoint[] points = parsePoints(pointsJson);
        wkPlanPointService.savePoints(taskId, version, Arrays.asList(points), currentId(session));
        return Result.ok("计划点已保存", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        wkPlanPointService.removePoint(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("批量删除完成",
                wkPlanPointService.batchRemovePoints(Arrays.asList(ids), currentId(session)));
    }

    private WkPlanPoint[] parsePoints(String pointsJson) {
        if (pointsJson == null || pointsJson.trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "计划点内容缺失");
        }
        try {
            return JsonUtil.mapper().readValue(pointsJson, WkPlanPoint[].class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "计划点格式不正确");
        }
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
