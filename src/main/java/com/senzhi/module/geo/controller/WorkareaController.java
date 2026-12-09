package com.senzhi.module.geo.controller;

import java.math.BigDecimal;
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
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.geo.service.GeoService;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.controller.M8FormTokens;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.org.service.M8Batch;
import com.senzhi.module.geo.pojo.WorkareaBoundary;
import com.senzhi.module.geo.vo.WorkareaGeometry;

/**
 * geo 模块，作业区页面及两端共用接口。
 * @author M8
 * @since 2026-12-08
 */
@Controller
@RequestMapping("/geo/workarea")
public class WorkareaController {
    @Autowired
    private GeoService service;

    /**
     * 打开列表或编辑页。
     * @param view 视图选择
     * @param session 当前会话
     * @param model 页面模型
     * @return 逻辑视图名
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/list", params = {"!options", "!token"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    public String list(@RequestParam(value = "view", required = false) String view, HttpSession session, Model model) {
        M8Actor actor = M8Actor.from(session);
        model.addAttribute("geoWorkareaWrite", actor.canWrite());
        model.addAttribute("geoWorkareaCreate", actor.canWrite());
        return "form".equals(view) ? "geo/workarea/form" : "geo/workarea/list";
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
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    public String detailView(HttpSession session, Model model) {
        model.addAttribute("geoWorkareaWrite", M8Actor.from(session).canWrite());
        return "geo/workarea/detail";
    }

    /**
     * 分页读取已授权的作业区。
     * @param query 筛选与分页参数
     * @param session 当前会话
     * @return 统一分页响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping("/page")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<PageResult<Workarea>> page(M8Query query, HttpSession session) {
        return Result.ok(service.pageWorkarea(query, M8Actor.from(session)));
    }

    /**
     * 读取一条已授权的作业区。
     * @param id 记录主键
     * @param session 当前会话
     * @return 统一详情响应
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/detail", params = "!view")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<Workarea> detail(@RequestParam(value = "id", required = false) Long id, HttpSession session) {
        return Result.ok(service.findWorkarea(id, M8Actor.from(session)));
    }

    /**
     * 保存作业区。
     * @param row 表单字段
     * @param changeReason 变更原因
     * @param formToken 一次性表单令牌
     * @param request 当前请求
     * @param session 当前会话
     * @return 保存记录的主键
     * @throws BusinessException 业务条件校验失败
     */
    @PostMapping("/save")
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER"})
    @ResponseBody
    public Result<Long> save(Workarea row, @RequestParam(value = "changeReason", required = false) String changeReason, @RequestParam(value = "formToken", required = false) String formToken,
            HttpServletRequest request, HttpSession session) {
        M8FormTokens.consume(request, session, formToken);
        return Result.ok(service.saveWorkarea(row, changeReason, M8Actor.from(session)));
    }

    /**
     * 移除单条作业区。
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
        service.removeWorkarea(id, M8Actor.from(session));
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
        return Result.ok(M8Batch.execute(ids, id -> service.removeWorkarea(id, actor)));
    }

    /**
     * 读取地图数据。
     * @param id 作业区主键
     * @param session 当前会话
     * @return 作业区、分区、样线样点、任务数
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/geometry", params = {"!history", "!longitude", "!latitude"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<WorkareaGeometry> geometry(@RequestParam(value = "id", required = false) Long id, HttpSession session) {
        return Result.ok(service.findGeometry(id, M8Actor.from(session)));
    }

    /**
     * 读取历史边界列表。
     * @param id 作业区主键
     * @param session 当前会话
     * @return 作业区历史快照
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/geometry", params = {"history=true", "!longitude", "!latitude"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<List<WorkareaBoundary>> history(@RequestParam(value = "id", required = false) Long id, HttpSession session) {
        return Result.ok(service.listBoundaryVersions(id, M8Actor.from(session)));
    }

    /**
     * 核验当前坐标是否位于作业区。
     * @param id 作业区主键
     * @param longitude WGS84 经度
     * @param latitude WGS84 纬度
     * @param session 当前会话
     * @return 是否在区内
     * @throws BusinessException 业务条件校验失败
     */
    @GetMapping(value = "/geometry", params = {"!history", "longitude", "latitude"})
    @RequireRole({"ROLE_SUPER_ADMIN", "ROLE_ADMIN", "ROLE_ORG_MANAGER", "ROLE_WORKER", "ROLE_EXPERT", "ROLE_USER"})
    @ResponseBody
    public Result<Boolean> checkPoint(@RequestParam(value = "id", required = false) Long id, @RequestParam(value = "longitude", required = false) BigDecimal longitude,
                                      @RequestParam(value = "latitude", required = false) BigDecimal latitude, HttpSession session) {
        return Result.ok(service.findPointInWorkarea(id, longitude, latitude, M8Actor.from(session)));
    }

}
